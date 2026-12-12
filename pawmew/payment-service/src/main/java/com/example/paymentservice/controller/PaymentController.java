package com.example.paymentservice.controller;

import com.example.paymentservice.dto.PaymentLink;
import com.example.paymentservice.dto.PaymentResult;
import com.example.paymentservice.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    // Người thanh toán lấy từ token; số tiền lấy từ đơn
    @PostMapping("/bookings/{bookingId}/pay")
    public PaymentLink pay(@AuthenticationPrincipal Jwt jwt, @PathVariable String bookingId, HttpServletRequest request) {
        return service.start(jwt.getSubject(), bookingId, clientIp(request));
    }

    // VNPay đưa khách về trang kết quả, trang đó gửi nguyên các tham số vnp_ lên đây
    @GetMapping("/vnpay/return")
    public PaymentResult vnpayReturn(@RequestParam Map<String, String> params) {
        Map<String, String> vnp = new LinkedHashMap<>();
        params.forEach((key, value) -> {
            if (key.startsWith("vnp_")) {
                vnp.put(key, value);
            }
        });
        return service.handleReturn(vnp);
    }

    // VNPay không nhận địa chỉ IPv6
    private static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        String ip = forwarded != null && !forwarded.isBlank() ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
        return ip.contains(":") ? "127.0.0.1" : ip;
    }
}
