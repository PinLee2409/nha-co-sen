package com.example.paymentservice.dto;

/**
 * Số tiền khi huỷ đơn: refund là phần khách được hoàn, sitterEarning là phần người chăm giữ,
 * platformFee là phí nền tảng. late: huỷ sau hạn huỷ miễn phí. paid: đơn đã thanh toán chưa.
 */
public record CancelQuote(boolean paid, long amount, long refund, long sitterEarning, long platformFee,
                          boolean late, String cancelledBy) {
}
