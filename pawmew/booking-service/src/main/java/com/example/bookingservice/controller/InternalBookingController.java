package com.example.bookingservice.controller;

import com.example.bookingservice.service.BookingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

// Chỉ payment-service gọi, gateway không mở đường này ra ngoài. Chưa cấu hình khoá thì đóng hẳn.
@RestController
@RequestMapping("/internal/bookings")
public class InternalBookingController {

    private final BookingService service;
    private final String apiKey;

    public InternalBookingController(BookingService service, @Value("${internal.api-key:}") String apiKey) {
        this.service = service;
        this.apiKey = apiKey;
    }

    @GetMapping("/{id}")
    public BookingService.PaymentInfo get(@PathVariable String id,
                                          @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        check(key);
        return service.paymentInfo(id);
    }

    // Gọi lại nhiều lần vẫn an toàn: đơn đã xác nhận thì trả về luôn
    @PostMapping("/{id}/paid")
    public BookingService.PaymentInfo paid(@PathVariable String id,
                                           @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        check(key);
        return service.markPaid(id);
    }

    private void check(String key) {
        if (apiKey.isBlank() || key == null || !MessageDigest.isEqual(
                apiKey.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
