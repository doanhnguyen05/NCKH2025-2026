package vn.edu.doanhnguyen.securedocs.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.doanhnguyen.securedocs.crypto.AesProperties;
import vn.edu.doanhnguyen.securedocs.crypto.AesUtil;
import vn.edu.doanhnguyen.securedocs.dto.DoctorAddRecordRequest;
import vn.edu.doanhnguyen.securedocs.dto.DoctorUpdateRecordRequest;
import vn.edu.doanhnguyen.securedocs.entity.MedicalRecord;
import vn.edu.doanhnguyen.securedocs.entity.Patient;
import vn.edu.doanhnguyen.securedocs.repository.MedicalRecordRepository;
import vn.edu.doanhnguyen.securedocs.repository.PatientRepository;
import vn.edu.doanhnguyen.securedocs.search.PatientMetadataDoc;
import vn.edu.doanhnguyen.securedocs.search.PatientMetadataRepository;
import vn.edu.doanhnguyen.securedocs.dto.DoctorProfileResponse;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final PatientRepository patientRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PatientMetadataRepository patientMetadataRepository;
    private final AesProperties aesProperties;

    // 1. TÌM KIẾM
    public List<PatientMetadataDoc> searchPatients(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            List<PatientMetadataDoc> allDocs = new ArrayList<>();
            patientMetadataRepository.findAll().forEach(allDocs::add);
            return allDocs;
        }
        return patientMetadataRepository.findByPatientCodeContainingOrFullNameContainingOrCccdContaining(
                keyword, keyword, keyword
        );
    }

    // =========================================================================
    // 2. LẤY CHI TIẾT (ĐÃ FIX: Hỗ trợ cả dữ liệu chưa mã hóa)
    // =========================================================================
    // File: vn/edu/doanhnguyen/securedocs/service/DoctorService.java

    public Map<String, Object> getPatientHistoryDetail(String patientCode) {
        Patient patient = patientRepository.findByPatientCode(patientCode)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bệnh nhân: " + patientCode));

        Map<String, Object> response = new HashMap<>();
        response.put("fullName", patient.getFullName());
        response.put("patientCode", patient.getPatientCode());

        List<MedicalRecord> records = medicalRecordRepository.findByPatientIdOrderByCreatedAtDesc(patient.getId());

        List<Map<String, Object>> decryptedRecords = records.stream().map(record -> {
            Map<String, Object> recMap = new HashMap<>();
            recMap.put("id", record.getId());
            recMap.put("createdAt", record.getCreatedAt());

            // --- BẮT ĐẦU SỬA ---
            String rawContent;
            try {
                // 1. Thử giải mã (dành cho dữ liệu mới nhập từ web)
                rawContent = AesUtil.decrypt(record.getEncryptedContent(), aesProperties.getKey(), aesProperties.getIv());
            } catch (Exception e) {
                // 2. Nếu lỗi (do dữ liệu cũ là text thường), LẤY LUÔN TEXT GỐC
                rawContent = record.getEncryptedContent();
            }

            // 3. Tách chuỗi theo định dạng "Chẩn đoán: ... | Phác đồ: ..."
            String diagnosis = rawContent;
            String treatment = "";

            if (rawContent != null && rawContent.contains("|")) {
                String[] parts = rawContent.split("\\|");
                diagnosis = parts[0].replace("Chẩn đoán:", "").trim();
                if (parts.length > 1) {
                    treatment = parts[1].replace("Phác đồ:", "").trim();
                }
            }
            // --- KẾT THÚC SỬA ---

            recMap.put("diagnosis", diagnosis);
            recMap.put("treatment", treatment);
            return recMap;
        }).collect(Collectors.toList());

        response.put("records", decryptedRecords);
        return response;
    }

    // 3. THÊM MỚI
    @Transactional
    public Map<String, Object> addMedicalRecord(DoctorAddRecordRequest req) {
        Patient patient = patientRepository.findByPatientCode(req.getPatientCode())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bệnh nhân"));

        String rawContent = "Chẩn đoán: " + req.getDiagnosis() + " | Phác đồ: " + req.getTreatment();

        try {
            String encryptedContent = AesUtil.encrypt(rawContent, aesProperties.getKey(), aesProperties.getIv());
            MedicalRecord record = new MedicalRecord();
            record.setPatient(patient);
            record.setEncryptedContent(encryptedContent);
            record.setCreatedAt(LocalDateTime.now());
            medicalRecordRepository.save(record);
            return Map.of("status", "SUCCESS", "message", "Thêm thành công");
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    // 4. CẬP NHẬT
    @Transactional
    public Map<String, Object> updateMedicalRecord(DoctorUpdateRecordRequest req) {
        MedicalRecord record = medicalRecordRepository.findById(req.getRecordId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ ID: " + req.getRecordId()));

        String rawContent = "Chẩn đoán: " + req.getDiagnosis() + " | Phác đồ: " + req.getTreatment();
        try {
            record.setEncryptedContent(AesUtil.encrypt(rawContent, aesProperties.getKey(), aesProperties.getIv()));
            medicalRecordRepository.save(record);
            return Map.of("status", "SUCCESS", "message", "Cập nhật thành công");
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    // 5. XÓA
    @Transactional
    public Map<String, Object> deleteMedicalRecord(Long recordId) {
        medicalRecordRepository.deleteById(recordId);
        return Map.of("status", "SUCCESS", "message", "Đã xóa");
    }

    // 6. SYNC ES
    public void syncToElasticsearch() {
        List<Patient> allPatients = patientRepository.findAll();
        List<PatientMetadataDoc> docs = allPatients.stream().map(p -> {
            PatientMetadataDoc doc = new PatientMetadataDoc();
            doc.setId(p.getId().toString());
            doc.setPatientCode(p.getPatientCode());
            doc.setFullName(p.getFullName());
            if (p.getCccdEncrypted() != null) {
                try {
                    doc.setCccd(AesUtil.decrypt(p.getCccdEncrypted(), aesProperties.getKey(), aesProperties.getIv()));
                } catch (Exception e) { doc.setCccd(""); }
            } else doc.setCccd("");
            return doc;
        }).collect(Collectors.toList());
        patientMetadataRepository.saveAll(docs);
    }

    public DoctorProfileResponse getDoctorProfile(String username) {
        // Giả sử bạn lấy thông tin từ bảng users thông qua một UserRepository
        // Ở đây tôi viết logic mô phỏng dựa trên dữ liệu hiện tại của bạn
        return DoctorProfileResponse.builder()
                .username(username)
                .fullName("Bác sĩ " + username) // Sau này bạn có thể join bảng để lấy tên thật
                .role("DOCTOR")
                .email(username + "@securedocs.vn")
                .build();
    }
}