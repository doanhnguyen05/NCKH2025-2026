package vn.edu.doanhnguyen.securedocs.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DoctorAddRecordRequest {
    @NotBlank
    private String patientCode; // Mã bệnh nhân (ví dụ: BN001)

    @NotBlank
    private String diagnosis;   // Chẩn đoán (Plain text)

    @NotBlank
    private String treatment;   // Phác đồ điều trị (Plain text)
}