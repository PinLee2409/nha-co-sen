package com.example.paymentservice.service;

import com.example.paymentservice.client.BookingClient;
import com.example.paymentservice.enums.PaymentStatus;
import com.example.paymentservice.enums.PayoutStatus;
import com.example.paymentservice.enums.RefundReason;
import com.example.paymentservice.enums.RefundStatus;
import com.example.paymentservice.enums.SettlementType;
import com.example.paymentservice.event.RefundEvent;
import com.example.paymentservice.event.PaymentEventPublisher;
import com.example.paymentservice.model.PaymentTransaction;
import com.example.paymentservice.model.Refund;
import com.example.paymentservice.repository.PaymentTransactionRepository;
import com.example.paymentservice.repository.RefundRepository;
import com.example.paymentservice.service.RefundPolicy.Actor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RefundServiceTests {

    private final PaymentTransactionRepository transactions = mock(PaymentTransactionRepository.class);
    private final RefundRepository refunds = mock(RefundRepository.class);
    private final BookingClient bookings = mock(BookingClient.class);
    private final PaymentEventPublisher events = mock(PaymentEventPublisher.class);
    private final RefundService service = new RefundService(transactions, refunds, bookings, events);

    private final UUID bookingId = UUID.randomUUID();
    private final UUID customer = UUID.randomUUID();
    private final UUID sitter = UUID.randomUUID();

    private void booking(Instant freeCancelUntil) {
        when(bookings.find(bookingId.toString())).thenReturn(Optional.of(new BookingClient.Booking(bookingId.toString(),
                "PM-ABC12345", customer.toString(), sitter.toString(), "CONFIRMED", 300_000L,
                Instant.now().plus(Duration.ofDays(30)), Instant.now().plus(Duration.ofDays(30)), freeCancelUntil)));
    }

    private PaymentTransaction paid() {
        var tx = PaymentTransaction.builder().id(UUID.randomUUID()).bookingId(bookingId).bookingCode("PM-ABC12345")
                .payerId(customer).sitterId(sitter).amount(300_000L).vnpTxnRef("PM1").status(PaymentStatus.SUCCESS).build();
        when(transactions.findFirstByBookingIdAndStatus(bookingId, PaymentStatus.SUCCESS)).thenReturn(Optional.of(tx));
        return tx;
    }

    @Test
    void completingGivesTheSitterTheirShareAndRefundsNothing() {
        var tx = paid();

        service.settleCompletion(bookingId.toString());
        var settledAt = tx.getSettledAt();
        service.settleCompletion(bookingId.toString());

        assertEquals(SettlementType.COMPLETED, tx.getSettlementType());
        assertEquals(270_000, tx.getSitterEarning());
        assertEquals(30_000, tx.getPlatformFee());
        assertEquals(0, tx.getRefundAmount());
        assertEquals(PayoutStatus.UNPAID, tx.getPayoutStatus());
        assertEquals(settledAt, tx.getSettledAt());
        verifyNoInteractions(refunds);
    }

    @Test
    void anAdminCancellationRefundsEverythingWithoutAPenalty() {
        booking(Instant.now().minus(Duration.ofHours(1)));
        var tx = paid();

        var result = service.settleCancellation(bookingId.toString(), Actor.ADMIN, "VCB - 0123 - AN");

        assertEquals(300_000, result.refund());
        assertEquals(0, tx.getSitterEarning());
        assertEquals(0, tx.getSitterPenaltyAmount());
        assertEquals(PayoutStatus.NONE, tx.getPayoutStatus());
        var saved = ArgumentCaptor.forClass(Refund.class);
        verify(refunds).save(saved.capture());
        assertNull(saved.getValue().getRefundBankInfo());
    }

    @Test
    void cancellingLateSplitsTheMoneyAndQueuesTheRefund() {
        booking(Instant.now().minus(Duration.ofHours(1)));
        var tx = paid();

        var result = service.settleCancellation(bookingId.toString(), Actor.CUSTOMER, "  VCB - 0123 - AN  ");

        assertEquals(150_000, result.refund());
        assertTrue(result.late());
        assertEquals(SettlementType.CANCEL_LATE, tx.getSettlementType());
        assertEquals(120_000, tx.getSitterEarning());
        assertEquals(30_000, tx.getPlatformFee());
        assertEquals(PayoutStatus.UNPAID, tx.getPayoutStatus());
        assertNotNull(tx.getSettledAt());
        var saved = ArgumentCaptor.forClass(Refund.class);
        verify(refunds).save(saved.capture());
        assertEquals(150_000, saved.getValue().getAmount());
        assertEquals(RefundReason.CANCELLATION, saved.getValue().getReason());
        assertEquals("VCB - 0123 - AN", saved.getValue().getRefundBankInfo());
    }

    @Test
    void aSitterCannotChooseWhereTheCustomersRefundGoes() {
        booking(Instant.now().plus(Duration.ofDays(2)));
        paid();

        service.settleCancellation(bookingId.toString(), Actor.SITTER, "TAI-KHOAN-CUA-SITTER");

        var saved = ArgumentCaptor.forClass(Refund.class);
        verify(refunds).save(saved.capture());
        assertEquals(300_000, saved.getValue().getAmount());
        assertNull(saved.getValue().getRefundBankInfo());
    }

    @Test
    void cancellingTwiceDoesNotCreateASecondRefund() {
        booking(Instant.now().plus(Duration.ofDays(2)));
        paid();

        service.settleCancellation(bookingId.toString(), Actor.CUSTOMER, null);
        var again = service.settleCancellation(bookingId.toString(), Actor.CUSTOMER, null);

        assertEquals(300_000, again.refund());
        verify(refunds, times(1)).save(any());
    }

    @Test
    void unpaidBookingHasNothingToRefund() {
        booking(Instant.now().plus(Duration.ofDays(2)));
        when(transactions.findFirstByBookingIdAndStatus(bookingId, PaymentStatus.SUCCESS)).thenReturn(Optional.empty());

        var result = service.settleCancellation(bookingId.toString(), Actor.CUSTOMER, null);

        assertFalse(result.paid());
        verify(refunds, never()).save(any());
    }

    @Test
    void quoteIsOnlyForTheTwoPeopleOfTheBooking() {
        booking(Instant.now().plus(Duration.ofDays(2)));
        var tx = paid();
        when(transactions.findFirstByBookingIdAndStatusOrderByCreatedAtDesc(bookingId, PaymentStatus.SUCCESS)).thenReturn(Optional.of(tx));

        assertEquals("CUSTOMER", service.quote(customer.toString(), bookingId.toString()).cancelledBy());
        assertEquals("SITTER", service.quote(sitter.toString(), bookingId.toString()).cancelledBy());
        var error = assertThrows(ResponseStatusException.class, () -> service.quote(UUID.randomUUID().toString(), bookingId.toString()));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void duplicateOrClosedBookingsAreRefundedInFull() {
        var tx = paid();

        service.refundInFull(tx, RefundReason.ORPHANED);

        assertEquals(300_000, tx.getRefundAmount());
        assertNotNull(tx.getSettledAt());
        var saved = ArgumentCaptor.forClass(Refund.class);
        verify(refunds).save(saved.capture());
        assertEquals(300_000, saved.getValue().getAmount());
        assertNull(saved.getValue().getRefundBankInfo());
    }

    private Refund pendingRefund(String bank) {
        var refund = Refund.builder().id(UUID.randomUUID()).paymentTransaction(paid()).bookingId(bookingId)
                .payerId(customer).amount(150_000L).reason(RefundReason.CANCELLATION).refundBankInfo(bank).build();
        when(refunds.findById(refund.getId())).thenReturn(Optional.of(refund));
        return refund;
    }

    @Test
    void onlyThePayerCanSetTheBankAccountWhileTheRefundIsPending() {
        var refund = pendingRefund(null);

        assertEquals("VCB - 0123 - AN", service.setBankInfo(customer.toString(), refund.getId(), " VCB - 0123 - AN ").refundBankInfo());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> service.setBankInfo(UUID.randomUUID().toString(), refund.getId(), "x")).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> service.setBankInfo(customer.toString(), refund.getId(), "  ")).getStatusCode());
        refund.setStatus(RefundStatus.COMPLETED);
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.setBankInfo(customer.toString(), refund.getId(), "VCB")).getStatusCode());
    }

    @Test
    void adminNeedsTheBankAccountAndATransferReferenceToCompleteARefund() {
        var withoutBank = pendingRefund(null);
        var admin = UUID.randomUUID().toString();
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.complete(admin, withoutBank.getId(), "FT123")).getStatusCode());

        var refund = pendingRefund("VCB - 0123 - AN");
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> service.complete(admin, refund.getId(), " ")).getStatusCode());

        var done = service.complete(admin, refund.getId(), "FT123");
        assertEquals(RefundStatus.COMPLETED, done.status());
        assertEquals("FT123", done.transferRef());
        assertNotNull(refund.getCompletedAt());
        // Báo cho khách đúng một lần, không kèm số tài khoản
        var event = ArgumentCaptor.forClass(RefundEvent.class);
        verify(events).publish(event.capture());
        assertEquals("REFUND_COMPLETED", event.getValue().type());
        assertEquals(refund.getPayerId().toString(), event.getValue().recipientUserId());
        assertEquals("FT123", event.getValue().transferRef());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.complete(admin, refund.getId(), "FT999")).getStatusCode());
    }
}
