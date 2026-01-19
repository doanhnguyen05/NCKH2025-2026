package vn.edu.doanhnguyen.securedocs.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String patientCode;

    @Column(nullable = false)
    private String fullName;

    // CCCD sẽ lưu dạng encrypted
    @Column(columnDefinition = "TEXT")
    private String cccdEncrypted;

    // Tiền sử bệnh lý sẽ lưu dạng encrypted  ✅ THÊM MỚI để fix lỗi compile
    @Column(columnDefinition = "TEXT")
    private String medicalHistoryEncrypted;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Patient() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPatientCode() { return patientCode; }
    public void setPatientCode(String patientCode) { this.patientCode = patientCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getCccdEncrypted() { return cccdEncrypted; }
    public void setCccdEncrypted(String cccdEncrypted) { this.cccdEncrypted = cccdEncrypted; }

    // ✅ getter/setter mới để PatientService dùng được
    public String getMedicalHistoryEncrypted() { return medicalHistoryEncrypted; }
    public void setMedicalHistoryEncrypted(String medicalHistoryEncrypted) { this.medicalHistoryEncrypted = medicalHistoryEncrypted; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
