package com.example.paymentservice.controller;

import com.example.paymentservice.dto.Earnings;
import com.example.paymentservice.dto.Payout;
import com.example.paymentservice.enums.PayoutStatus;
import com.example.paymentservice.service.PayoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

// Người chăm chỉ thấy và sửa phần của chính mình: id lấy từ token
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PayoutController {

    public record PayRequest(List<UUID> transactionIds, String transferRef) {
    }

    private final PayoutService service;

    @GetMapping("/earnings/mine")
    public Earnings mine(@AuthenticationPrincipal Jwt jwt) {
        return service.mine(jwt.getSubject());
    }

    @PutMapping("/earnings/bank-info")
    public Earnings setBankInfo(@AuthenticationPrincipal Jwt jwt, @RequestBody Map<String, String> body) {
        return service.setBankInfo(jwt.getSubject(), body.get("bankInfo"));
    }

    // ---------- quản trị (SecurityConfig chỉ cho ADMIN) ----------

    // status=UNPAID (mặc định): chờ trả; status=PAID: đã trả
    @GetMapping("/admin/payouts")
    public List<Payout> forAdmin(@RequestParam(defaultValue = "UNPAID") PayoutStatus status) {
        return service.forAdmin(status);
    }

    @PostMapping("/admin/payouts/{sitterId}/pay")
    public Payout pay(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID sitterId, @RequestBody PayRequest request) {
        return service.pay(jwt.getSubject(), sitterId, request.transactionIds(), request.transferRef());
    }
}
