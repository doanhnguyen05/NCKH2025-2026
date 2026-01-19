package vn.edu.doanhnguyen.securedocs.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DoctorProfileResponse {
    private String username;
    private String fullName;
    private String role;
    private String email;
    private String specialty;
    private String phone;
}