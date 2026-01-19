package vn.edu.doanhnguyen.securedocs.dto;

import lombok.Data;

@Data
public class PatientRecordRequest {
    private String patientCode;

    // Getter/Setter thủ công phòng hờ Lombok lỗi
    public String getPatientCode() {
        return patientCode;
    }
    public void setPatientCode(String patientCode) {
        this.patientCode = patientCode;
    }
}