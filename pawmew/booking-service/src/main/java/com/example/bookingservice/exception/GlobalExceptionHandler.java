package com.example.bookingservice.exception;

import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.NoSuchElementException;

// Lỗi trả dạng {"message": "..."} giống identity-pet-service.
// Không trả ex.getMessage() ra ngoài: trong đó có tên lớp, câu SQL, địa chỉ service nội bộ. Chi tiết nằm ở log.
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleStatus(ResponseStatusException ex) {
        return error(ex.getStatusCode().value(), ex.getReason());
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, String>> handleIdentity(FeignException ex) {
        log.warn("Gọi identity lỗi: {}", ex.getMessage());
        return error(HttpStatus.SERVICE_UNAVAILABLE.value(), "Chưa lấy được hồ sơ, bạn thử lại sau nha");
    }

    // Hai người cùng sửa một đơn, ví dụ khách huỷ đúng lúc người chăm nhận
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, String>> handleStale(OptimisticLockingFailureException ex) {
        return error(HttpStatus.CONFLICT.value(), "Trạng thái đơn đã thay đổi, bạn tải lại trang nha");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .findFirst()
                .orElse("Dữ liệu không hợp lệ");
        return error(HttpStatus.BAD_REQUEST.value(), message);
    }

    // JSON hỏng, sai kiểu dữ liệu, ngày giờ viết sai
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, String>> handleUnreadable(Exception ex) {
        return error(HttpStatus.BAD_REQUEST.value(), "Dữ liệu gửi lên không đúng định dạng");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleConflict(DataIntegrityViolationException ex) {
        log.warn("Database từ chối dữ liệu", ex);
        return error(HttpStatus.CONFLICT.value(), "Dữ liệu bị trùng hoặc không hợp lệ");
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NoSuchElementException ex) {
        return error(HttpStatus.NOT_FOUND.value(), "Không tìm thấy dữ liệu");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpected(Exception ex) {
        // Lỗi chuẩn của Spring (sai đường dẫn, sai phương thức...) vẫn giữ mã 4xx của nó
        if (ex instanceof ErrorResponse response && response.getStatusCode().is4xxClientError()) {
            return error(response.getStatusCode().value(), "Yêu cầu không hợp lệ");
        }
        log.error("Lỗi chưa xử lý", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Có lỗi xảy ra, bạn thử lại sau nha");
    }

    private static ResponseEntity<Map<String, String>> error(int status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message == null ? "Có lỗi xảy ra" : message));
    }
}
