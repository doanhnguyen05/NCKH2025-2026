package vn.edu.doanhnguyen.securedocs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.edu.doanhnguyen.securedocs.entity.MedicalRecord;

import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    // Method query đúng cú pháp Spring Data JPA
    // Tên PHẢI là: findBy + TênFieldTrongEntity + _ + TênFieldCon + OrderBy + TrườngSắpXếp + Desc
    // Field là "patient" (tên biến trong MedicalRecord), field con là "id" → patient_Id
    List<MedicalRecord> findByPatientIdOrderByCreatedAtDesc(Long patientId);
}