package com.example.paymentservice.controller;

import com.example.paymentservice.dto.CancelQuote;
import com.example.paymentservice.service.RefundPolicy.Actor;
import com.example.paymentservice.service.RefundService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

// Chỉ booking-service gọi, gateway không mở đường này ra ngoài. Chưa cấu hình khoá thì đóng hẳn.
@RestController
@RequestMapping("/internal/payments")
public class InternalPaymentController {

    private final RefundService service;
    private final String apiKey;

    public InternalPaymentController(RefundService service, @Value("${internal.api-key:}") String apiKey) {
        this.service = service;
        this.apiKey = apiKey;
    }

    // Người chăm vừa chăm xong: ghi tiền công để quản trị viên chuyển sau
    @PostMapping("/bookings/{bookingId}/complete")
    public void complete(@PathVariable String bookingId,
                         @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        requireKey(key);
        service.settleCompletion(bookingId);
    }

    // Booking vừa huỷ đơn: chốt tiền hoàn cho khách. cancelledBy là CUSTOMER, SITTER hoặc ADMIN.
    @PostMapping("/bookings/{bookingId}/cancel")
    public CancelQuote cancel(@PathVariable String bookingId, @RequestBody Map<String, String> body,
                              @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        requireKey(key);
        Actor by;
        try {
            by = Actor.valueOf(String.valueOf(body.get("cancelledBy")));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cancelledBy phải là CUSTOMER, SITTER hoặc ADMIN");
        }
        return service.settleCancellation(bookingId, by, body.get("refundBankInfo"));
    }

    private void requireKey(String key) {
        if (apiKey.isBlank() || key == null || !MessageDigest.isEqual(
                apiKey.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
