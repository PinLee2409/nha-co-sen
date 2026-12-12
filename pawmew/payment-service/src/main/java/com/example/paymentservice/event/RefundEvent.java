package com.example.paymentservice.event;

/**
 * Phát khi admin đã chuyển tiền hoàn cho khách. type: REFUND_COMPLETED.
 * Không kèm số tài khoản để thông tin ngân hàng không nằm trong hàng đợi hay email.
 */
public record RefundEvent(String type, String refundId, String bookingId, String bookingCode, String recipientUserId,
                          long amount, String transferRef) {
}
