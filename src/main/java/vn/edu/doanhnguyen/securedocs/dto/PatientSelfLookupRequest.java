package vn.edu.doanhnguyen.securedocs.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PatientSelfLookupRequest {
    @NotBlank
    private String patientCode;
}
