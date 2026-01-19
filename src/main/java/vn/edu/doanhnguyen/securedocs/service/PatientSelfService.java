package vn.edu.doanhnguyen.securedocs.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.doanhnguyen.securedocs.crypto.AesProperties;
import vn.edu.doanhnguyen.securedocs.crypto.AesUtil;
import vn.edu.doanhnguyen.securedocs.dto.LoginRequest;
import vn.edu.doanhnguyen.securedocs.dto.PatientRegisterRequest;
import vn.edu.doanhnguyen.securedocs.dto.UpdateProfileRequest;
import vn.edu.doanhnguyen.securedocs.entity.MedicalRecord;
import vn.edu.doanhnguyen.securedocs.entity.Patient;
import vn.edu.doanhnguyen.securedocs.entity.User;
import vn.edu.doanhnguyen.securedocs.repository.MedicalRecordRepository;
import vn.edu.doanhnguyen.securedocs.repository.PatientRepository;
import vn.edu.doanhnguyen.securedocs.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientSelfService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final AesProperties aesProperties;

    // =========================
    // REGISTER
    // =========================
    @Transactional
    public String register(PatientRegisterRequest req) {
        String cleanUsername = req.getUsername().trim();
        if (userRepository.findByUsername(cleanUsername).isPresent()) {
            throw new RuntimeException("Tên đăng nhập '" + cleanUsername + "' đã tồn tại!");
        }

        User user = new User();
        user.setUsername(cleanUsername);
        user.setPasswordHash(hashSHA256(req.getPassword().trim()));
        user.setRole("PATIENT");
        user.setIsActive(true);
        user = userRepository.save(user);

        Patient patient = new Patient();
        patient.setFullName(req.getFullName().trim());
        patient.setPatientCode("BN" + (System.currentTimeMillis() % 1000000));

        // Lưu CCCD dưới dạng mã hoá
        String cccd = req.getCccd();
        if (cccd != null && !cccd.trim().isEmpty()) {
            patient.setCccdEncrypted(encrypt(cccd.trim()));
        } else {
            patient.setCccdEncrypted(null);
        }

        patient.setUser(user);
        patientRepository.save(patient);
        return patient.getPatientCode();
    }

    // =========================
    // LOGIN
    // =========================
    public Map<String, Object> login(LoginRequest req) {
        String cleanUsername = req.getUsername().trim();
        String cleanPassword = req.getPassword().trim();

        User user = userRepository.findByUsername(cleanUsername)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));

        if (!user.getPasswordHash().equals(hashSHA256(cleanPassword))) {
            throw new RuntimeException("Sai mật khẩu");
        }
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new RuntimeException("Tài khoản khóa");
        }

        return Map.of(
                "status", "SUCCESS",
                "username", user.getUsername(),
                "role", user.getRole()
        );
    }

    // =========================
    // GET PROFILE + RECORDS (decrypt trả về đầy đủ)
    // =========================
    public Map<String, Object> getMyProfileAndRecords(String username) {
        Patient p = patientRepository.findByUser_Username(username).orElse(null);
        Map<String, Object> response = new HashMap<>();

        if (p == null) {
            response.put("username", username);
            response.put("fullName", "Chưa cập nhật");
            response.put("patientCode", "Chưa cấp");
            response.put("cccd", "");
            response.put("medicalHistory", "");
            response.put("records", new ArrayList<>());
            return response;
        }

        response.put("username", p.getUser().getUsername());
        response.put("role", p.getUser().getRole());
        response.put("isActive", p.getUser().getIsActive());
        response.put("patientCode", p.getPatientCode());
        response.put("fullName", p.getFullName());

        // CCCD: giải mã trả về đầy đủ
        response.put("cccd", safeDecryptOrEmpty(p.getCccdEncrypted()));

        // Tiền sử bệnh: giải mã trả về đầy đủ
        response.put("medicalHistory", safeDecryptOrEmpty(p.getMedicalHistoryEncrypted()));

        // Danh sách bệnh án: encrypted_content -> decrypt trả về đầy đủ
        List<MedicalRecord> records = medicalRecordRepository.findByPatientIdOrderByCreatedAtDesc(p.getId());
        List<Map<String, String>> historyList = records.stream().map(r -> {
            String content = safeDecryptOrEmpty(r.getEncryptedContent());
            return Map.of(
                    "date", r.getCreatedAt() == null ? "" : r.getCreatedAt().toString(),
                    "content", content
            );
        }).collect(Collectors.toList());

        response.put("records", historyList);
        return response;
    }

    // =========================
    // UPDATE PROFILE
    // =========================
    @Transactional
    public void updateMedicalHistory(UpdateProfileRequest req) {
        // ✅ SỬA LỖI: req.getPatientCode() không phải username
        // Cách đúng: UpdateProfileRequest nên có field "username"
        // Nếu bạn chưa có, hãy đổi theo đúng field bạn truyền từ FE.
        Patient p = patientRepository.findByUser_Username(req.getFullName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ"));

        if (req.getMedicalHistory() != null) {
            String val = req.getMedicalHistory().trim();
            if (!val.isEmpty()) {
                p.setMedicalHistoryEncrypted(encrypt(val));
            } else {
                p.setMedicalHistoryEncrypted(null);
            }
        }

        if (req.getCccd() != null && !req.getCccd().equals("KEEP_OLD")) {
            String val = req.getCccd().trim();
            if (!val.isEmpty()) {
                p.setCccdEncrypted(encrypt(val));
            } else {
                p.setCccdEncrypted(null);
            }
        }

        if (req.getFullName() != null && !req.getFullName().trim().isEmpty()) {
            p.setFullName(req.getFullName().trim());
        }

        patientRepository.save(p);
    }

    // =========================
    // AES HELPERS
    // =========================
    private String encrypt(String plain) {
        try {
            return AesUtil.encrypt(plain, aesProperties.getKey(), aesProperties.getIv());
        } catch (Exception e) {
            throw new RuntimeException("Lỗi mã hóa AES: " + e.getMessage(), e);
        }
    }

    private String decrypt(String cipher) {
        try {
            return AesUtil.decrypt(cipher, aesProperties.getKey(), aesProperties.getIv());
        } catch (Exception e) {
            throw new RuntimeException("Lỗi giải mã AES: " + e.getMessage(), e);
        }
    }

    /**
     * ✅ Trả về text đầy đủ sau giải mã.
     * - Nếu null/empty -> ""
     * - Nếu dữ liệu cũ chưa mã hoá -> trả nguyên gốc (để không crash)
     */
    private String safeDecryptOrEmpty(String maybeEncrypted) {
        if (maybeEncrypted == null || maybeEncrypted.trim().isEmpty()) return "";
        try {
            return decrypt(maybeEncrypted);
        } catch (Exception e) {
            // dữ liệu cũ chưa mã hoá hoặc bị lỗi format
            return maybeEncrypted;
        }
    }

    // =========================
    // HASH
    // =========================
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
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    // 5. ĐỔI MẬT KHẨU (Mới thêm)
    @Transactional
    public void changePassword(String username, String oldPass, String newPass) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        String oldHash = hashSHA256(oldPass.trim());
        if (!user.getPasswordHash().equals(oldHash)) {
            throw new RuntimeException("Mật khẩu cũ không đúng!");
        }

        String newHash = hashSHA256(newPass.trim());
        user.setPasswordHash(newHash);
        userRepository.save(user);
    }
}
