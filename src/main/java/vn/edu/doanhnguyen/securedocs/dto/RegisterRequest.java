package vn.edu.doanhnguyen.securedocs.dto;

import lombok.Data; // Đảm bảo project đã có dependency Lombok

@Data // Tự động sinh Getter, Setter, toString...
public class RegisterRequest {
    private String username;
    private String password;
    private String role;

    // Nếu không dùng Lombok, bạn PHẢI viết thủ công các hàm dưới đây:
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

}