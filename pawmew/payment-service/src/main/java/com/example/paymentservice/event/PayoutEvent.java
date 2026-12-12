package com.example.paymentservice.event;

/**
 * Phát khi admin đã chuyển tiền công cho người chăm. type: PAYOUT_COMPLETED.
 * Không kèm số tài khoản để thông tin ngân hàng không nằm trong hàng đợi hay email.
 */
public record PayoutEvent(String type, String payoutId, String recipientUserId, long amount, int bookingCount,
                          String transferRef) {
}
