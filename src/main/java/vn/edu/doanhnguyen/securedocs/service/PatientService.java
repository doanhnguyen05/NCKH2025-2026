package vn.edu.doanhnguyen.securedocs.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.doanhnguyen.securedocs.crypto.AesProperties;
import vn.edu.doanhnguyen.securedocs.crypto.AesUtil;
import vn.edu.doanhnguyen.securedocs.dto.ChangePasswordRequest;
import vn.edu.doanhnguyen.securedocs.dto.CreatePatientRequest;
import vn.edu.doanhnguyen.securedocs.entity.Patient;
import vn.edu.doanhnguyen.securedocs.repository.PatientRepository;
import vn.edu.doanhnguyen.securedocs.search.PatientMetadataDoc;
import vn.edu.doanhnguyen.securedocs.search.PatientMetadataRepository;

import java.util.HashMap;
import java.util.Map;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final PatientMetadataRepository metadataRepository;
    private final AesProperties aesProperties;

    public PatientService(PatientRepository patientRepository,
                          PatientMetadataRepository metadataRepository,
                          AesProperties aesProperties) {
        this.patientRepository = patientRepository;
        this.metadataRepository = metadataRepository;
        this.aesProperties = aesProperties;
    }

    // 1. Hàm xem hồ sơ (Giải mã để hiển thị lên Web)
    public Map<String, String> getPatientRecords(String patientCode) {
        Patient p = patientRepository.findByPatientCode(patientCode)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bệnh nhân: " + patientCode));

        Map<String, String> result = new HashMap<>();
        result.put("patientCode", p.getPatientCode());
        result.put("fullName", p.getFullName());

        try {
            // Giải mã CCCD
            result.put("cccd", AesUtil.decrypt(p.getCccdEncrypted(), aesProperties.getKey(), aesProperties.getIv()));

            // Giải mã bệnh án (nếu có)
            if (p.getMedicalHistoryEncrypted() != null) {
                result.put("medicalHistory", AesUtil.decrypt(p.getMedicalHistoryEncrypted(), aesProperties.getKey(), aesProperties.getIv()));
            } else {
                result.put("medicalHistory", "");
            }
        } catch (Exception e) {
            result.put("error", "Lỗi giải mã: " + e.getMessage());
        }
        return result;
    }

    // 2. Hàm cập nhật hồ sơ (Mã hóa để lưu xuống DB)
    @Transactional
    public Patient updatePatientInfo(CreatePatientRequest req) {
        Patient patient = patientRepository.findByPatientCode(req.getPatientCode())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Patient Code: " + req.getPatientCode()));

        // Mã hóa dữ liệu nhạy cảm
        String cccdEnc = AesUtil.encrypt(req.getCccd(), aesProperties.getKey(), aesProperties.getIv());

        // Xử lý medicalHistory (Bệnh sử)
        String historyEnc = null;
        if (req.getMedicalHistory() != null && !req.getMedicalHistory().isEmpty()) {
            historyEnc = AesUtil.encrypt(req.getMedicalHistory(), aesProperties.getKey(), aesProperties.getIv());
        }

        // Lưu MySQL
        patient.setFullName(req.getFullName());
        patient.setCccdEncrypted(cccdEnc);
        patient.setMedicalHistoryEncrypted(historyEnc);

        Patient saved = patientRepository.save(patient);

        // Lưu Elastic (chỉ lưu metadata)
        try {
            PatientMetadataDoc doc = new PatientMetadataDoc();
            doc.setId(saved.getId().toString());
            doc.setPatientCode(saved.getPatientCode());
            doc.setFullName(saved.getFullName());
            doc.setCccd(req.getCccd());
            metadataRepository.save(doc);
        } catch (Exception e) {
            System.err.println("Lỗi index Elastic: " + e.getMessage());
        }

        return saved;
    }

    @Transactional
    public Patient createPatient(CreatePatientRequest req) {
        return updatePatientInfo(req);
    }

    // 3. Hàm đổi mật khẩu (Đã sửa lỗi cú pháp)
    @Transactional
    public void changePassword(ChangePasswordRequest req) {
        System.out.println("Yêu cầu đổi pass cho user: " + req.getUsername());

        // Kiểm tra input cơ bản
        if (req.getUsername() == null || req.getOldPassword() == null) {
            throw new IllegalArgumentException("Thông tin không hợp lệ: Thiếu username hoặc mật khẩu cũ");
        }

        // TODO: Kết nối với UserRepository thật để đổi mật khẩu
        // Đây là code giả lập (Demo logic)

        // Ví dụ giả lập check mật khẩu cũ là "123456"
        if ("admin".equals(req.getUsername()) && !"123456".equals(req.getOldPassword())) {
            throw new IllegalArgumentException("Mật khẩu cũ không đúng (Demo)");
        }

        System.out.println("Đã đổi mật khẩu thành công (Mô phỏng) sang: " + req.getNewPassword());
    }
}