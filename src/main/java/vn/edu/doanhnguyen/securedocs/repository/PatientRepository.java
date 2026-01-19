package vn.edu.doanhnguyen.securedocs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.edu.doanhnguyen.securedocs.entity.Patient;

import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // Tìm bệnh nhân theo mã (Bác sĩ dùng)
    Optional<Patient> findByPatientCode(String patientCode);

    // Tìm bệnh nhân theo username (Bệnh nhân dùng khi đăng nhập)
    // Cú pháp này yêu cầu trong Entity Patient phải có quan hệ @OneToOne với User
    Optional<Patient> findByUser_Username(String username);
}