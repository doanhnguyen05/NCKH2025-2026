package vn.edu.doanhnguyen.securedocs.dto;

import lombok.Data;

@Data
public class PatientRegisterRequest {
    private String username;    // Tên đăng nhập
    private String password;    // Mật khẩu
    private String fullName;    // Họ tên
    private String cccd;        // Số CCCD (để mã hóa)
}