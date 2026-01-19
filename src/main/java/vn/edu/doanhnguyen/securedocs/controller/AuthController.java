package vn.edu.doanhnguyen.securedocs.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.doanhnguyen.securedocs.dto.LoginRequest;
import vn.edu.doanhnguyen.securedocs.entity.User;
import vn.edu.doanhnguyen.securedocs.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Cho phép gọi từ file HTML
public class AuthController {

    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        // 1. Tìm user trong database
        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));

        // 2. Kiểm tra mật khẩu (So khớp mã băm SHA-256)
        if (!user.getPasswordHash().equals(hashSHA256(req.getPassword()))) {
            return ResponseEntity.badRequest().body("Sai mật khẩu");
        }

        // 3. Quan trọng: Trả về ROLE để Frontend biết đường điều hướng
        return ResponseEntity.ok(Map.of(
                "status", "SUCCESS",
                "username", user.getUsername(),
                "role", user.getRole() // Ví dụ: "ADMIN", "DOCTOR", "PATIENT"
        ));
    }

    // Hàm phụ trợ để băm mật khẩu
    private String hashSHA256(String base) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(base.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception ex) { throw new RuntimeException(ex); }
    }
}