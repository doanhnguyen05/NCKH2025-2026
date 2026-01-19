package vn.edu.doanhnguyen.securedocs.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.doanhnguyen.securedocs.dto.AdminUserRequest;
import vn.edu.doanhnguyen.securedocs.entity.User;
import vn.edu.doanhnguyen.securedocs.service.AdminService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;

    // Lấy danh sách users
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // Tạo user mới
    @PostMapping("/users")
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody AdminUserRequest req) {
        return ResponseEntity.ok(adminService.createUser(req));
    }

    // Khóa/Mở user (Dùng method PUT vì là cập nhật trạng thái)
    @PutMapping("/users/{id}/toggle-status")
    public ResponseEntity<Map<String, Object>> toggleStatus(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleUserStatus(id));
    }
    @GetMapping("/master-key")
    public ResponseEntity<Map<String, String>> getMasterKey() {
        // Trong thực tế, cần bắt nhập lại mật khẩu Admin mới cho xem
        // Ở đây mình làm đơn giản trả về luôn
        return ResponseEntity.ok(adminService.getMasterKeyInfo());
    }
}