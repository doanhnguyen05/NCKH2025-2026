package vn.edu.doanhnguyen.securedocs.dto;

import lombok.Data;

@Data
public class CreatePatientRequest {
    private String patientCode;
    private String fullName;
    private String cccd;
    // Đây là trường quan trọng bạn đang thiếu
    private String medicalHistory;

    // --- THÊM THỦ CÔNG CÁC HÀM NÀY ĐỂ CHẮC CHẮN HẾT LỖI ---

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
    }

    public String getPatientCode() {
        return patientCode;
    }

    public void setPatientCode(String patientCode) {
        this.patientCode = patientCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getCccd() {
        return cccd;
    }

    public void setCccd(String cccd) {
        this.cccd = cccd;
    }
}