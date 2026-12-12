package com.example.paymentservice.dto;

/**
 * Tiền của các đơn đã thanh toán trong một kỳ. collected = refunded + sitterEarning + platformFee + phần chưa chốt
 * (đơn chưa chăm xong). Thanh toán trùng được hoàn nguyên nên không tính.
 */
public record MoneyTotals(long bookings, long collected, long refunded, long sitterEarning, long platformFee) {
}
