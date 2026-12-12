package com.example.paymentservice.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Tiền công gộp theo người chăm, cho trang quản trị.
 * Khoản chờ trả: paidAt và transferRef là null. Khoản đã trả: một lần chuyển khoản là một Payout.
 */
public record Payout(UUID sitterId, String bankInfo, long total, Instant paidAt, String transferRef,
                     List<EarningItem> items) {
}
