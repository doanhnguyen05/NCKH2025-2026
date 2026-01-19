package vn.edu.doanhnguyen.securedocs.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.edu.doanhnguyen.securedocs.dto.AdminUserRequest;
import vn.edu.doanhnguyen.securedocs.entity.User;
import vn.edu.doanhnguyen.securedocs.repository.UserRepository;

// --- DÒNG QUAN TRỌNG BẠN ĐANG THIẾU ---
import vn.edu.doanhnguyen.securedocs.crypto.AesProperties;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;

    // Tiêm (Inject) cấu hình Key vào để lấy thông tin
    private final AesProperties aesProperties;

    // 1. Lấy danh sách tất cả người dùng
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // 2. Tạo người dùng mới
    public Map<String, Object> createUser(AdminUserRequest req) {
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại!");
        }

        User u = new User();
        u.setUsername(req.getUsername());
        u.setRole(req.getRole());
        u.setIsActive(true); // Mặc định tạo xong là dùng được ngay

        u.setPasswordHash(hashSHA256(req.getPassword()));

        userRepository.save(u);
        return Map.of("status", "SUCCESS", "message", "Tạo tài khoản thành công!");
    }

    // 3. Khóa / Mở tài khoản
    public Map<String, Object> toggleUserStatus(Long userId) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy User ID: " + userId));

        boolean currentStatus = (u.getIsActive() == null) ? true : u.getIsActive();
        u.setIsActive(!currentStatus);

        userRepository.save(u);

        String msg = u.getIsActive() ? "Đã MỞ KHÓA tài khoản" : "Đã KHÓA tài khoản";
        return Map.of("status", "SUCCESS", "message", msg);
    }

    // 4. Lấy Master Key hiện tại (Để admin backup)
    public Map<String, String> getMasterKeyInfo() {
        // Bây giờ getKey() và getIv() sẽ hết báo đỏ
        return Map.of(
                "key", aesProperties.getKey(),
                "iv", aesProperties.getIv()
        );
    }

    // Hàm phụ trợ: Băm mật khẩu SHA-256
    private String hashSHA256(String originalString) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(originalString.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * encodedhash.length);
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi băm mật khẩu", e);
        }
    }
}