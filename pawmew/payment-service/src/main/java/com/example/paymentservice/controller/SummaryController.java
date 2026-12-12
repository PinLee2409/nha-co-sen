package com.example.paymentservice.controller;

import com.example.paymentservice.dto.PaymentSummary;
import com.example.paymentservice.service.SummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Chỉ ADMIN vào được (SecurityConfig)
@RestController
@RequestMapping("/api/payment/admin/summary")
@RequiredArgsConstructor
public class SummaryController {

    private final SummaryService service;

    @GetMapping
    public PaymentSummary summary() {
        return service.summary();
    }
}
