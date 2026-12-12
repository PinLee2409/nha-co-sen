package com.example.notificationservice.service;

import com.example.notificationservice.client.IdentityClient;
import com.example.notificationservice.enums.ReferenceType;
import com.example.notificationservice.event.BookingEvent;
import com.example.notificationservice.event.PayoutEvent;
import com.example.notificationservice.event.RefundEvent;
import com.example.notificationservice.mail.BrevoMailer;
import com.example.notificationservice.model.Notification;
import com.example.notificationservice.repository.NotificationRecipientRepository;
import com.example.notificationservice.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NotificationServiceTests {

    private final NotificationRepository notifications = mock(NotificationRepository.class);
    private final NotificationRecipientRepository recipients = mock(NotificationRecipientRepository.class);
    private final IdentityClient identity = mock(IdentityClient.class);
    private final BrevoMailer mailer = mock(BrevoMailer.class);
    private final NotificationService service = new NotificationService(notifications, recipients, identity, mailer,
            TransactionOperations.withoutTransaction());

    private BookingEvent event(String type) {
        return new BookingEvent(type, UUID.randomUUID().toString(), "PM-ABC12345", UUID.randomUUID().toString(),
                "Lan", Instant.parse("2099-01-10T02:00:00Z"));
    }

    @Test
    void savesBellNotificationAndEmailsTheRecipient() {
        var event = event("BOOKING_REQUESTED");
        when(notifications.save(any())).thenAnswer(call -> call.getArgument(0));
        when(identity.contact(event.recipientUserId()))
                .thenReturn(Optional.of(new IdentityClient.Contact(event.recipientUserId(), "a@example.test", "An")));

        service.onBookingEvent(event);

        verify(recipients).save(any());
        verify(mailer).send(eq("a@example.test"), eq("An"), eq("Có khách đặt lịch mới"),
                contains("Lan muốn đặt lịch PM-ABC12345 lúc 09:00 10/01/2099"));
    }

    @Test
    void sameEventIsNotNotifiedTwice() {
        var event = event("BOOKING_ACCEPTED");
        when(notifications.existsByDedupeKey("BOOKING_ACCEPTED:" + event.bookingId())).thenReturn(true);

        service.onBookingEvent(event);

        verify(notifications, never()).save(any());
        verifyNoInteractions(mailer);
    }

    @Test
    void bellStillWorksWhenEmailCannotBeFound() {
        var event = event("BOOKING_EXPIRED");
        when(notifications.save(any())).thenAnswer(call -> call.getArgument(0));
        when(identity.contact(any())).thenReturn(Optional.empty());

        service.onBookingEvent(event);

        verify(recipients).save(any());
        verifyNoInteractions(mailer);
    }

    @Test
    void paidBookingTellsTheSitterTheyAreConfirmed() {
        var event = event("BOOKING_PAID");
        when(notifications.save(any())).thenAnswer(call -> call.getArgument(0));

        service.onBookingEvent(event);

        var saved = org.mockito.ArgumentCaptor.forClass(Notification.class);
        verify(notifications).save(saved.capture());
        assertEquals("Lan đã thanh toán đơn PM-ABC12345", saved.getValue().getTitle());
    }

    @Test
    void paidOutEarningsTellTheSitterTheAmountAndTransferReference() {
        var event = new PayoutEvent("PAYOUT_COMPLETED", UUID.randomUUID().toString(), UUID.randomUUID().toString(),
                390_000, 2, "FT123");

        var text = NotificationService.text(event);

        assertEquals("390.000 đ tiền công của 2 đơn đã được chuyển khoản cho bạn. Mã chuyển khoản: FT123.", text[1]);
    }

    @Test
    void everyAdminActionHasItsOwnMessage() {
        for (String type : new String[]{"BOOKING_ADMIN_CANCELLED", "BOOKING_ADMIN_REFUNDED",
                "BOOKING_ADMIN_CANCELLED_SITTER", "BOOKING_ADMIN_COMPLETED_SITTER"}) {
            var text = NotificationService.text(new com.example.notificationservice.event.BookingEvent(type,
                    UUID.randomUUID().toString(), "PM-ABC", UUID.randomUUID().toString(), "An", null));

            assertNotNull(text, type);
            assertTrue(text[0].contains("PM-ABC"), type);
            // Cột type trong database dài 40 ký tự
            assertTrue(type.length() <= 40, type);
        }
    }

    private RefundEvent refunded() {
        return new RefundEvent("REFUND_COMPLETED", UUID.randomUUID().toString(), UUID.randomUUID().toString(),
                "PM-ABC12345", UUID.randomUUID().toString(), 150_000, "FT123");
    }

    @Test
    void completedRefundTellsTheCustomerTheAmountAndTransferReference() {
        var event = refunded();
        when(notifications.save(any())).thenAnswer(call -> call.getArgument(0));
        when(identity.contact(event.recipientUserId()))
                .thenReturn(Optional.of(new IdentityClient.Contact(event.recipientUserId(), "a@example.test", "An")));

        service.onRefundEvent(event);

        var saved = org.mockito.ArgumentCaptor.forClass(Notification.class);
        verify(notifications).save(saved.capture());
        // Loại và tham chiếu phải khớp ràng buộc của bảng notifications
        assertEquals("REFUND", saved.getValue().getType());
        assertEquals(ReferenceType.REFUND, saved.getValue().getReferenceType());
        assertEquals(UUID.fromString(event.refundId()), saved.getValue().getReferenceId());
        verify(recipients).save(any());
        verify(mailer).send(eq("a@example.test"), eq("An"), eq("PawMew đã hoàn tiền đơn PM-ABC12345"),
                contains("150.000 đ của đơn PM-ABC12345 đã được chuyển khoản cho bạn. Mã chuyển khoản: FT123."));
    }

    @Test
    void sameRefundIsNotNotifiedTwice() {
        var event = refunded();
        when(notifications.existsByDedupeKey("REFUND_COMPLETED:" + event.refundId())).thenReturn(true);

        service.onRefundEvent(event);

        verify(notifications, never()).save(any());
        verifyNoInteractions(mailer);
    }

    @Test
    void customerIsRemindedToGiveABankAccountWhenTheSitterCancelsAPaidBooking() {
        String[] text = NotificationService.text(event("BOOKING_CANCELLED_REFUND"));

        assertEquals("Lan đã huỷ đơn PM-ABC12345", text[0]);
        assertTrue(text[1].contains("nhập tài khoản nhận tiền"));
    }

    @Test
    void customerIsToldWhenAnUnpaidBookingCloses() {
        String[] text = NotificationService.text(event("BOOKING_PAYMENT_EXPIRED"));

        assertEquals("Đơn PM-ABC12345 đã hết hạn thanh toán", text[0]);
        assertTrue(text[1].contains("chưa được thanh toán"));
    }

    @Test
    void unknownEventTypeIsIgnored() {
        Optional<Notification> saved = service.save(event("BOOKING_SOMETHING_ELSE"));

        assertTrue(saved.isEmpty());
        verify(notifications, never()).save(any());
    }
}
