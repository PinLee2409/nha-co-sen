package com.example.paymentservice.service;

import com.example.paymentservice.client.BookingClient;
import com.example.paymentservice.client.BookingClient.PaidResult;
import com.example.paymentservice.enums.PaymentStatus;
import com.example.paymentservice.model.PaymentTransaction;
import com.example.paymentservice.repository.PaymentTransactionRepository;
import com.example.paymentservice.vnpay.VnpaySigner;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.example.paymentservice.vnpay.VnpaySignerTests.parse;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PaymentServiceTests {

    private static final String SECRET = "test-secret";
    private final PaymentTransactionRepository transactions = mock(PaymentTransactionRepository.class);
    private final BookingClient bookings = mock(BookingClient.class);
    private final RefundService refunds = mock(RefundService.class);
    private final PaymentService service = new PaymentService(transactions, bookings, refunds, "TMN123", SECRET,
            "https://pay.example.test/vpcpay", "http://localhost:3000/return", Duration.ofMinutes(15));

    private final String customer = UUID.randomUUID().toString();
    private final String bookingId = UUID.randomUUID().toString();

    private BookingClient.Booking booking(String status) {
        return new BookingClient.Booking(bookingId, "PM-ABC12345", customer, UUID.randomUUID().toString(), status,
                300_000L, Instant.now().plus(Duration.ofDays(2)), Instant.now().plus(Duration.ofDays(2)), null);
    }

    // ---------- tạo link ----------

    @Test
    void linkCarriesTheBookingAmountAndAValidSignature() {
        when(bookings.find(bookingId)).thenReturn(Optional.of(booking("AWAITING_PAYMENT")));

        String url = service.start(customer, bookingId, "127.0.0.1").paymentUrl();

        assertTrue(url.startsWith("https://pay.example.test/vpcpay?"));
        Map<String, String> fields = parse(url.substring(url.indexOf('?') + 1));
        assertEquals("30000000", fields.get("vnp_Amount"));
        assertEquals("TMN123", fields.get("vnp_TmnCode"));
        assertTrue(new VnpaySigner(SECRET).verify(fields));
        var saved = ArgumentCaptor.forClass(PaymentTransaction.class);
        verify(transactions).save(saved.capture());
        assertEquals(PaymentStatus.PENDING, saved.getValue().getStatus());
        assertEquals(fields.get("vnp_TxnRef"), saved.getValue().getVnpTxnRef());
        assertEquals(300_000L, saved.getValue().getAmount());
    }

    @Test
    void onlyTheCustomerOfAnAwaitingBookingCanPay() {
        when(bookings.find(bookingId)).thenReturn(Optional.of(booking("AWAITING_PAYMENT")));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.start(UUID.randomUUID().toString(), bookingId, "127.0.0.1"));

        when(bookings.find(bookingId)).thenReturn(Optional.of(booking("CONFIRMED")));
        assertStatus(HttpStatus.CONFLICT, () -> service.start(customer, bookingId, "127.0.0.1"));

        when(bookings.find(bookingId)).thenReturn(Optional.of(booking("PENDING_SITTER")));
        assertStatus(HttpStatus.CONFLICT, () -> service.start(customer, bookingId, "127.0.0.1"));

        when(bookings.find(bookingId)).thenReturn(Optional.empty());
        assertStatus(HttpStatus.NOT_FOUND, () -> service.start(customer, bookingId, "127.0.0.1"));
        verify(transactions, never()).save(any());
    }

    @Test
    void bookingPastItsPaymentDeadlineCannotBePaid() {
        var late = new BookingClient.Booking(bookingId, "PM-ABC12345", customer, UUID.randomUUID().toString(),
                "AWAITING_PAYMENT", 300_000L, Instant.now().minusSeconds(5), Instant.now().plus(Duration.ofDays(2)), null);
        when(bookings.find(bookingId)).thenReturn(Optional.of(late));

        assertStatus(HttpStatus.CONFLICT, () -> service.start(customer, bookingId, "127.0.0.1"));
    }

    @Test
    void withoutVnpayCredentialsPaymentIsUnavailable() {
        var unconfigured = new PaymentService(transactions, bookings, refunds, "", "", "https://pay.example.test",
                "http://localhost:3000/return", Duration.ofMinutes(15));

        assertStatus(HttpStatus.SERVICE_UNAVAILABLE, () -> unconfigured.start(customer, bookingId, "127.0.0.1"));
    }

    // ---------- kết quả trả về ----------

    private PaymentTransaction pending() {
        var tx = PaymentTransaction.builder().id(UUID.randomUUID()).bookingId(UUID.fromString(bookingId))
                .bookingCode("PM-ABC12345").payerId(UUID.fromString(customer)).sitterId(UUID.randomUUID())
                .amount(300_000L).vnpTxnRef("PMABC12345999").build();
        when(transactions.findByVnpTxnRef("PMABC12345999")).thenReturn(Optional.of(tx));
        return tx;
    }

    private Map<String, String> returned(String responseCode, String status) {
        Map<String, String> fields = new HashMap<>();
        fields.put("vnp_TxnRef", "PMABC12345999");
        fields.put("vnp_Amount", "30000000");
        fields.put("vnp_ResponseCode", responseCode);
        fields.put("vnp_TransactionStatus", status);
        fields.put("vnp_TransactionNo", "14000001");
        return parse(new VnpaySigner(SECRET).signedQuery(fields));
    }

    @Test
    void successfulPaymentConfirmsTheBooking() {
        var tx = pending();
        when(bookings.markPaid(bookingId)).thenReturn(PaidResult.CONFIRMED);

        var result = service.handleReturn(returned("00", "00"));

        assertEquals("SUCCESS", result.status());
        assertTrue(result.confirmed());
        assertEquals(PaymentStatus.SUCCESS, tx.getStatus());
        assertEquals("14000001", tx.getTransactionNo());
        assertNotNull(tx.getPaidAt());
    }

    @Test
    void returningAgainDoesNotChargeOrChangeAnything() {
        var tx = pending();
        when(bookings.markPaid(bookingId)).thenReturn(PaidResult.CONFIRMED);
        service.handleReturn(returned("00", "00"));

        var again = service.handleReturn(returned("00", "00"));

        assertEquals("SUCCESS", again.status());
        assertEquals(PaymentStatus.SUCCESS, tx.getStatus());
    }

    @Test
    void cancelledOrFailedPaymentLeavesTheBookingAlone() {
        var tx = pending();

        var result = service.handleReturn(returned("24", "02"));

        assertEquals("FAILED", result.status());
        assertEquals(PaymentStatus.FAILED, tx.getStatus());
        verify(bookings, never()).markPaid(any());
    }

    @Test
    void forgedOrAlteredResultsAreRefused() {
        var tx = pending();
        Map<String, String> forged = returned("00", "00");
        forged.put("vnp_ResponseCode", "00");
        forged.put("vnp_Amount", "100");

        assertStatus(HttpStatus.BAD_REQUEST, () -> service.handleReturn(forged));
        // Chữ ký đúng nhưng số tiền không khớp giao dịch
        Map<String, String> wrongAmount = new HashMap<>();
        wrongAmount.put("vnp_TxnRef", "PMABC12345999");
        wrongAmount.put("vnp_Amount", "100");
        wrongAmount.put("vnp_ResponseCode", "00");
        wrongAmount.put("vnp_TransactionStatus", "00");
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.handleReturn(parse(new VnpaySigner(SECRET).signedQuery(wrongAmount))));
        assertEquals(PaymentStatus.PENDING, tx.getStatus());
        verify(bookings, never()).markPaid(any());
    }

    @Test
    void paymentForAClosedBookingIsKeptForARefund() {
        var tx = pending();
        when(bookings.markPaid(bookingId)).thenReturn(PaidResult.REJECTED);

        var result = service.handleReturn(returned("00", "00"));

        assertEquals("ORPHANED", result.status());
        verify(refunds).refundInFull(tx, com.example.paymentservice.enums.RefundReason.ORPHANED);
        assertFalse(result.confirmed());
        assertEquals(PaymentStatus.ORPHANED, tx.getStatus());
    }

    @Test
    void secondPaymentForTheSameBookingIsADuplicate() {
        var tx = pending();
        when(transactions.existsByBookingIdAndStatus(UUID.fromString(bookingId), PaymentStatus.SUCCESS)).thenReturn(true);

        var result = service.handleReturn(returned("00", "00"));

        assertEquals("DUPLICATE", result.status());
        verify(refunds).refundInFull(tx, com.example.paymentservice.enums.RefundReason.DUPLICATE);
        assertEquals(PaymentStatus.DUPLICATE, tx.getStatus());
        verify(bookings, never()).markPaid(any());
    }

    @Test
    void moneyReceivedIsNotLostWhenBookingServiceIsDown() {
        var tx = pending();
        when(bookings.markPaid(bookingId)).thenReturn(PaidResult.UNREACHABLE);

        var first = service.handleReturn(returned("00", "00"));

        assertEquals("SUCCESS", first.status());
        assertFalse(first.confirmed());
        assertEquals(PaymentStatus.SUCCESS, tx.getStatus());

        // Booking chạy lại, khách tải lại trang kết quả thì đơn được xác nhận
        when(bookings.markPaid(bookingId)).thenReturn(PaidResult.CONFIRMED);
        assertTrue(service.handleReturn(returned("00", "00")).confirmed());
    }

    private static void assertStatus(HttpStatus expected, Runnable action) {
        var error = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(expected, error.getStatusCode());
    }
}
