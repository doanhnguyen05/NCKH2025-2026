package vn.edu.doanhnguyen.securedocs.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Bắt lỗi khi không tìm thấy dữ liệu (IllegalArgumentException)
    // Ví dụ: Không tìm thấy bệnh nhân, Không tìm thấy hồ sơ ID...
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST) // Trả về lỗi 400 thay vì 500
                .body(Map.of("error", "DATA_NOT_FOUND", "message", ex.getMessage()));
    }

    // Bắt các lỗi không mong muốn khác (NullPointer, v.v.)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(Exception ex) {
        ex.printStackTrace(); // In lỗi ra Terminal để debug
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "SERVER_ERROR", "message", ex.getMessage()));
    }
}