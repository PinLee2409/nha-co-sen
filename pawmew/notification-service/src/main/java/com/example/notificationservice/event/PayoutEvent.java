package com.example.notificationservice.event;

/** Sự kiện do payment-service phát khi admin đã chuyển tiền công cho người chăm. type: PAYOUT_COMPLETED. */
public record PayoutEvent(String type, String payoutId, String recipientUserId, long amount, int bookingCount,
                          String transferRef) {
}
