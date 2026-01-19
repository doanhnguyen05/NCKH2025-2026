package vn.edu.doanhnguyen.securedocs.dto;

import lombok.Data;

@Data
public class AdminUserRequest {
    private String username;
    private String password;
    private String role; // "DOCTOR", "ADMIN", "NURSE"
}