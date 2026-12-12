package com.example.notificationservice.event;

/** Sự kiện do payment-service phát khi admin đã chuyển tiền hoàn cho khách. type: REFUND_COMPLETED. */
public record RefundEvent(String type, String refundId, String bookingId, String bookingCode, String recipientUserId,
                          long amount, String transferRef) {
}
