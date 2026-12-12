package com.example.paymentservice.dto;

/**
 * status: SUCCESS, FAILED, DUPLICATE (đơn đã được trả bằng giao dịch khác), ORPHANED (đơn không còn chờ thanh toán).
 * confirmed: đơn đã được chuyển sang "Đã xác nhận" chưa.
 */
public record PaymentResult(String status, String bookingId, String bookingCode, boolean confirmed, String message) {
}
