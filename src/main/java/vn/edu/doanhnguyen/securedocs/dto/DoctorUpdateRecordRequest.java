package vn.edu.doanhnguyen.securedocs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DoctorUpdateRecordRequest {
    @NotNull
    private Long recordId;      // ID của hồ sơ cần sửa

    @NotBlank
    private String diagnosis;   // Chẩn đoán mới

    @NotBlank
    private String treatment;   // Phác đồ điều trị mới
}