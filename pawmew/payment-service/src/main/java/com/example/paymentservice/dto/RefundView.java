package com.example.paymentservice.dto;

import com.example.paymentservice.enums.RefundReason;
import com.example.paymentservice.enums.RefundStatus;

import java.time.Instant;
import java.util.UUID;

/** refundBankInfo là tài khoản khách nhập để nhận tiền; null nếu khách chưa nhập. */
public record RefundView(UUID id, UUID bookingId, String bookingCode, long amount, RefundReason reason,
                         RefundStatus status, String refundBankInfo, String transferRef, Instant requestedAt,
                         Instant completedAt) {
}
