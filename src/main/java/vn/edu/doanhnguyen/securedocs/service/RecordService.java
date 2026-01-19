package vn.edu.doanhnguyen.securedocs.service;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.doanhnguyen.securedocs.crypto.AesProperties;
import vn.edu.doanhnguyen.securedocs.crypto.AesUtil;
import vn.edu.doanhnguyen.securedocs.dto.CreateRecordRequest;
import vn.edu.doanhnguyen.securedocs.entity.MedicalRecord;
import vn.edu.doanhnguyen.securedocs.entity.Patient;
import vn.edu.doanhnguyen.securedocs.repository.MedicalRecordRepository;
import vn.edu.doanhnguyen.securedocs.repository.PatientRepository;
import vn.edu.doanhnguyen.securedocs.spark.JobMaHoaSpark;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class RecordService {

    private final PatientRepository patientRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final JobMaHoaSpark jobMaHoaSpark;
    private final AesProperties aesProperties;

    public RecordService(PatientRepository patientRepository,
                         MedicalRecordRepository medicalRecordRepository,
                         JobMaHoaSpark jobMaHoaSpark,
                         AesProperties aesProperties) {
        this.patientRepository = patientRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.jobMaHoaSpark = jobMaHoaSpark;
        this.aesProperties = aesProperties;
    }

    @Transactional
    public MedicalRecord addRecord(Long patientId, CreateRecordRequest req) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bệnh nhân"));

        String raw = "DIAGNOSIS: " + req.getDiagnosis()
                + "\nLAB_RESULT: " + req.getLabResult()
                + "\nPRESCRIPTION: " + req.getPrescription();

        // Spark mã hóa AES
        String encrypted = jobMaHoaSpark.maHoaNoiDung(raw);

        MedicalRecord record = new MedicalRecord();
        record.setPatient(patient);
        record.setEncryptedContent(encrypted);
        record.setCreatedAt(LocalDateTime.now());

        return medicalRecordRepository.save(record);
    }

    public List<String> listDecryptedRecords(Long patientId) {
        List<MedicalRecord> records = medicalRecordRepository.findByPatientIdOrderByCreatedAtDesc(patientId);

        List<String> out = new ArrayList<>();
        for (MedicalRecord r : records) {
            out.add(AesUtil.decrypt(r.getEncryptedContent(), aesProperties.getKey(), aesProperties.getIv()));
        }
        return out;
    }
}
