package vn.edu.doanhnguyen.securedocs.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.doanhnguyen.securedocs.crypto.AesProperties;
import vn.edu.doanhnguyen.securedocs.crypto.AesUtil;
import vn.edu.doanhnguyen.securedocs.crypto.Sha256Util;
import vn.edu.doanhnguyen.securedocs.dto.LoginRequest;
import vn.edu.doanhnguyen.securedocs.dto.RegisterRequest;
import vn.edu.doanhnguyen.securedocs.entity.Patient;
import vn.edu.doanhnguyen.securedocs.entity.User;
import vn.edu.doanhnguyen.securedocs.repository.PatientRepository;
import vn.edu.doanhnguyen.securedocs.repository.UserRepository;

import java.security.SecureRandom;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final AesProperties aesProperties;

    public AuthService(UserRepository userRepository,
                       PatientRepository patientRepository,
                       AesProperties aesProperties) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.aesProperties = aesProperties;
    }

    /**
     * Bệnh nhân tự đăng ký:
     * - role luôn PATIENT (cấm tự tạo DOCTOR/ADMIN)
     * - hệ thống cấp mã bệnh nhân random BNxxxxxx
     * - tạo User + tạo Patient placeholder (đủ NOT NULL fields)
     * - trả patientCode để hiển thị cho bệnh nhân
     */
    @Transactional
    public String register(RegisterRequest req) {

        // Cấm đăng ký DOCTOR/ADMIN
        String roleReq = req.getRole() == null ? "" : req.getRole().trim().toUpperCase();
        if (!roleReq.isEmpty() && !"PATIENT".equals(roleReq)) {
            throw new IllegalArgumentException("Bác sĩ/Admin do hệ thống (Admin) tạo tài khoản, không thể tự đăng ký");
        }

        if (userRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại");
        }

        // 1) Tạo user (SHA-256)
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPasswordHash(Sha256Util.hash(req.getPassword()));
        u.setRole("PATIENT");
        userRepository.save(u);

        // 2) Sinh mã bệnh nhân random và tránh trùng
        String patientCode = generatePatientCode();
        while (patientRepository.findByPatientCode(patientCode).isPresent()) {
            patientCode = generatePatientCode();
        }

        // 3) Tạo patient placeholder (Patient entity của bạn NOT NULL fullName/cccdEncrypted)
        Patient p = new Patient();
        p.setPatientCode(patientCode);
        p.setFullName(req.getUsername()); // tạm thời
        p.setCccdEncrypted(AesUtil.encrypt("TEMP", aesProperties.getKey(), aesProperties.getIv()));
        patientRepository.save(p);

        return patientCode;
    }

    public String login(LoginRequest req) {
        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Sai username hoặc password"));

        String hash = Sha256Util.hash(req.getPassword());
        if (!hash.equals(user.getPasswordHash())) {
            throw new IllegalArgumentException("Sai username hoặc password");
        }

        return "LOGIN_OK role=" + user.getRole();
    }

    private String generatePatientCode() {
        SecureRandom r = new SecureRandom();
        int num = 100000 + r.nextInt(900000);
        return "BN" + num;
    }
}
