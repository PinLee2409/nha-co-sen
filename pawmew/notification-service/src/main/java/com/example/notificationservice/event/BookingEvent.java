package com.example.notificationservice.event;

import java.time.Instant;

/**
 * Sự kiện do booking-service phát khi đơn đổi trạng thái.
 * type: BOOKING_REQUESTED, BOOKING_ACCEPTED, BOOKING_REJECTED, BOOKING_PAID, BOOKING_CANCELLED, BOOKING_EXPIRED,
 * BOOKING_CANCELLED_REFUND (người chăm huỷ đơn đã thanh toán, khách được hoàn tiền),
 * BOOKING_PAYMENT_EXPIRED (khách không thanh toán trước giờ bắt đầu), BOOKING_STARTED, BOOKING_COMPLETED,
 * BOOKING_ADMIN_CANCELLED, BOOKING_ADMIN_REFUNDED (quản trị viên huỷ, báo khách),
 * BOOKING_ADMIN_CANCELLED_SITTER, BOOKING_ADMIN_COMPLETED_SITTER (báo người chăm).
 * actorName là người vừa thao tác (hiện trong nội dung thông báo cho recipientUserId).
 */
public record BookingEvent(String type, String bookingId, String bookingCode, String recipientUserId,
                           String actorName, Instant serviceStartAt) {
}
