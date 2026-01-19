package vn.edu.doanhnguyen.securedocs.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.doanhnguyen.securedocs.dto.LoginRequest;
import vn.edu.doanhnguyen.securedocs.dto.PatientRegisterRequest;
import vn.edu.doanhnguyen.securedocs.dto.UpdateProfileRequest;
import vn.edu.doanhnguyen.securedocs.service.PatientSelfService;

import java.util.Map;

@RestController
@RequestMapping("/patient-portal") // Đổi đường dẫn cho rõ ràng
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PatientSelfController {

    private final PatientSelfService service;

    // 1. Đăng ký
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody PatientRegisterRequest req) {
        String code = service.register(req);
        return ResponseEntity.ok("Đăng ký thành công! Mã bệnh nhân: " + code);
    }

    // 2. Đăng nhập
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(service.login(req));
    }

    // 3. Lấy hồ sơ (Gửi kèm username lên url)
    @GetMapping("/my-profile")
    public ResponseEntity<Map<String, Object>> getProfile(@RequestParam String username) {
        return ResponseEntity.ok(service.getMyProfileAndRecords(username));
    }

    // 4. Cập nhật tiền sử bệnh
    @PostMapping("/update-history")
    public ResponseEntity<String> updateHistory(@RequestBody UpdateProfileRequest req) {
        // Lưu ý: req.patientCode ở đây mình sẽ dùng để chứa username gửi từ client lên
        service.updateMedicalHistory(req);
        return ResponseEntity.ok("Cập nhật thành công!");
    }

    // 5. ĐỔI MẬT KHẨU (Mới thêm vào)
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> req) {
        try {
            // Lấy dữ liệu từ JSON gửi lên
            String username = req.get("username");
            String oldPass = req.get("oldPass");
            String newPass = req.get("newPass");

            service.changePassword(username, oldPass, newPass);
            return ResponseEntity.ok("Đổi mật khẩu thành công!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi: " + e.getMessage());
        }
    }
}