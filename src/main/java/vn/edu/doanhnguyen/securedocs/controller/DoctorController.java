package vn.edu.doanhnguyen.securedocs.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.doanhnguyen.securedocs.dto.DoctorAddRecordRequest;
import vn.edu.doanhnguyen.securedocs.dto.DoctorUpdateRecordRequest;
import vn.edu.doanhnguyen.securedocs.search.PatientMetadataDoc;
import vn.edu.doanhnguyen.securedocs.service.DoctorService;
import vn.edu.doanhnguyen.securedocs.dto.DoctorProfileResponse;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/doctor")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Cho phép gọi từ HTML bên ngoài (quan trọng khi test file HTML rời)
public class DoctorController {

    private final DoctorService doctorService;

    // 1. Tìm kiếm bệnh nhân
    @GetMapping("/search")
    public ResponseEntity<List<PatientMetadataDoc>> search(
            // QUAN TRỌNG: Thêm đoạn trong ngoặc này
            @RequestParam(name = "keyword", required = false, defaultValue = "") String keyword
    ) {
        return ResponseEntity.ok(doctorService.searchPatients(keyword));
    }

    // 2. Lấy chi tiết lịch sử khám (Bao gồm chức năng Xem lịch sử)
    @GetMapping("/history/{patientCode}")
    public ResponseEntity<Map<String, Object>> getHistory(@PathVariable String patientCode) {
        return ResponseEntity.ok(doctorService.getPatientHistoryDetail(patientCode));
    }

    // 3. Thêm hồ sơ bệnh án mới (Chức năng Thêm mới)
    @PostMapping("/records")
    public ResponseEntity<Map<String, Object>> addRecord(@RequestBody DoctorAddRecordRequest request) {
        return ResponseEntity.ok(doctorService.addMedicalRecord(request));
    }

    // 4. Cập nhật hồ sơ (Chức năng Sửa)
    @PutMapping("/records")
    public ResponseEntity<Map<String, Object>> updateRecord(@RequestBody DoctorUpdateRecordRequest request) {
        return ResponseEntity.ok(doctorService.updateMedicalRecord(request));
    }

    // 5. Xóa hồ sơ (Chức năng Xóa)
    @DeleteMapping("/records/{id}")
    public ResponseEntity<Map<String, Object>> deleteRecord(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.deleteMedicalRecord(id));
    }

    // 6. Đồng bộ dữ liệu Search (Nút màu xanh trên giao diện)
    @PostMapping("/sync-es")
    public ResponseEntity<String> syncData() {
        try {
            doctorService.syncToElasticsearch();
            return ResponseEntity.ok("Đồng bộ dữ liệu thành công!");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi đồng bộ: " + e.getMessage());
        }
    }

    @GetMapping("/profile/{username}")
    public ResponseEntity<DoctorProfileResponse> getProfile(@PathVariable String username) {
        return ResponseEntity.ok(doctorService.getDoctorProfile(username));
    }
}