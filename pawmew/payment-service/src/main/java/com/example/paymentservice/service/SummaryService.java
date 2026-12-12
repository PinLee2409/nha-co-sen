package com.example.paymentservice.service;

import com.example.paymentservice.dto.PaymentSummary;
import com.example.paymentservice.repository.PaymentTransactionRepository;
import com.example.paymentservice.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

// Số liệu cho trang tổng quan của quản trị viên
@Service
@RequiredArgsConstructor
public class SummaryService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final PaymentTransactionRepository transactions;
    private final RefundRepository refunds;

    @Transactional(readOnly = true)
    public PaymentSummary summary() {
        Instant monthStart = LocalDate.now(ZONE).withDayOfMonth(1).atStartOfDay(ZONE).toInstant();
        return new PaymentSummary(transactions.totalsSince(monthStart), transactions.totalsSince(Instant.EPOCH),
                refunds.pendingTally(), transactions.unpaidTally());
    }
}
