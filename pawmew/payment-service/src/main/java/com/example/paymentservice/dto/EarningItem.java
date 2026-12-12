package com.example.paymentservice.dto;

import com.example.paymentservice.enums.PayoutStatus;
import com.example.paymentservice.enums.SettlementType;

import java.time.Instant;
import java.util.UUID;

/** Tiền công của một đơn. type: COMPLETED (chăm xong) hoặc CANCEL_LATE (khách huỷ sát giờ). */
public record EarningItem(UUID id, String bookingCode, long amount, SettlementType type, Instant settledAt,
                          PayoutStatus status, Instant paidAt, String transferRef) {
}
