package com.example.paymentservice.controller;

import com.example.paymentservice.dto.CancelQuote;
import com.example.paymentservice.dto.RefundView;
import com.example.paymentservice.enums.RefundStatus;
import com.example.paymentservice.service.RefundService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

// Người dùng chỉ thấy và sửa khoản hoàn của chính mình: id lấy từ token
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService service;

    // Báo trước số tiền khi huỷ: khách và người chăm của đơn đều xem được
    @GetMapping("/bookings/{bookingId}/cancel-quote")
    public CancelQuote quote(@AuthenticationPrincipal Jwt jwt, @PathVariable String bookingId) {
        return service.quote(jwt.getSubject(), bookingId);
    }

    @GetMapping("/refunds/mine")
    public List<RefundView> mine(@AuthenticationPrincipal Jwt jwt) {
        return service.mine(jwt.getSubject());
    }

    @PutMapping("/refunds/{id}/bank-info")
    public RefundView setBankInfo(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                  @RequestBody Map<String, String> body) {
        return service.setBankInfo(jwt.getSubject(), id, body.get("bankInfo"));
    }

    // ---------- quản trị ----------

    // status=PENDING (mặc định): chờ hoàn; status=COMPLETED: đã hoàn
    @GetMapping("/admin/refunds")
    public List<RefundView> forAdmin(@RequestParam(defaultValue = "PENDING") RefundStatus status) {
        return service.forAdmin(status);
    }

    @PostMapping("/admin/refunds/{id}/complete")
    public RefundView complete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                               @RequestBody Map<String, String> body) {
        return service.complete(jwt.getSubject(), id, body.get("transferRef"));
    }
}
