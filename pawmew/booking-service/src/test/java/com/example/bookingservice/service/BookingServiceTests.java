package com.example.bookingservice.service;

import com.example.bookingservice.client.IdentityPetClient;
import com.example.bookingservice.client.PaymentClient;
import com.example.bookingservice.dto.request.BookingCreationRequest;
import com.example.bookingservice.dto.request.BookingCreationRequest.BookingDetailRequest;
import com.example.bookingservice.dto.request.BookingCreationRequest.BookingPetRequest;
import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.enums.ServiceType;
import com.example.bookingservice.enums.VaccinationStatus;
import com.example.bookingservice.event.BookingEventPublisher;
import com.example.bookingservice.mapper.BookingMapper;
import com.example.bookingservice.model.Booking;
import com.example.bookingservice.model.BookingDetail;
import com.example.bookingservice.repository.BookingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class BookingServiceTests {

    private final BookingRepository repository = mock(BookingRepository.class);
    private final IdentityPetClient identity = mock(IdentityPetClient.class);
    private final BookingEventPublisher events = mock(BookingEventPublisher.class);
    private final PaymentClient payments = mock(PaymentClient.class);
    private final BookingService service = new BookingService(repository, identity, new BookingMapper(), events, payments,
            org.springframework.transaction.support.TransactionOperations.withoutTransaction());

    private final Instant start = Instant.parse("2099-01-10T02:00:00Z");

    private void profiles(BigDecimal maxWeight) {
        when(identity.me("customer-token")).thenReturn(new IdentityPetClient.Account("customer", "Khách", "0900000001"));
        when(identity.me("sitter-token")).thenReturn(new IdentityPetClient.Account("sitter", "Người chăm", "0900000002"));
        when(identity.myPets("customer-token")).thenReturn(List.of(new IdentityPetClient.Pet("pet", "dog", "Chó",
                "Bơ", null, new BigDecimal("8"), VaccinationStatus.UP_TO_DATE, null)));
        when(identity.sitter("sitter")).thenReturn(new IdentityPetClient.Sitter("sitter", "Người chăm", "Quận 1", "TP.HCM",
                List.of(new IdentityPetClient.Offer("offer", ServiceType.BOARDING, "dog", 100_000L, null, maxWeight))));
        when(identity.mySitter("sitter-token")).thenReturn(new IdentityPetClient.MySitter("12 Lê Lợi", "Quận 1", "TP.HCM"));
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        when(repository.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
    }

    private BookingCreationRequest boarding(int nights, String petId) {
        return new BookingCreationRequest("sitter", null, List.of(new BookingDetailRequest(ServiceType.BOARDING,
                null, null, null, null, start, start.plus(Duration.ofDays(nights)),
                List.of(new BookingPetRequest(petId, null)))));
    }

    @Test
    void priceComesFromSitterServiceAndContactsStayHiddenUntilAccepted() {
        profiles(null);

        var created = service.create("customer", "customer-token", boarding(3, "pet"));
        verify(events).publish(eq("BOOKING_REQUESTED"), any(), eq("sitter"), eq("Khách"));

        assertEquals(300_000L, created.totalAmount());
        assertEquals(BookingStatus.PENDING_SITTER, created.status());
        assertNull(created.sitterPhone());
        assertNull(created.details().get(0).serviceAddress());

        var saved = org.mockito.ArgumentCaptor.forClass(Booking.class);
        verify(repository).save(saved.capture());
        when(repository.findById("id")).thenReturn(Optional.of(saved.getValue()));
        var accepted = service.accept("sitter", "sitter-token", "id");

        assertEquals(BookingStatus.AWAITING_PAYMENT, accepted.status());
        verify(events).publish(eq("BOOKING_ACCEPTED"), any(), eq("customer"), eq("Người chăm"));
        assertEquals("0900000001", accepted.customerPhone());
        assertEquals("12 Lê Lợi", accepted.details().get(0).serviceAddress());
    }

    @Test
    void rejectsPetsThatTheSitterDoesNotTake() {
        profiles(new BigDecimal("5"));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.create("customer", "customer-token", boarding(1, "pet")));
        // Bé của người khác
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.create("customer", "customer-token", boarding(1, "other")));
        verify(repository, never()).save(any());
    }

    @Test
    void sitterCannotAnswerAfterTheDeadline() {
        profiles(null);
        Booking late = new Booking();
        late.setCustomerId("customer");
        late.setSitterId("sitter");
        late.setSitterResponseDeadline(Instant.now().minusSeconds(60));
        late.setServiceStartAt(start);
        when(repository.findById("id")).thenReturn(Optional.of(late));

        assertStatus(HttpStatus.CONFLICT, () -> service.reject("sitter", "id"));
        assertEquals(BookingStatus.EXPIRED, late.getStatus());
        // Người ngoài cuộc không thấy đơn
        assertStatus(HttpStatus.NOT_FOUND, () -> service.cancel("stranger", "id", null));
    }

    private Booking visit(String id, BookingStatus status, ServiceType type, Instant from, Instant to) {
        var detail = new BookingDetail();
        detail.setServiceType(type);
        detail.setServiceStartAt(from);
        detail.setServiceEndAt(to);
        Booking booking = new Booking();
        booking.setId(id);
        booking.setCustomerId("customer");
        booking.setSitterId("sitter");
        booking.setStatus(status);
        booking.setSitterResponseDeadline(Instant.now().plus(Duration.ofHours(1)));
        booking.setServiceStartAt(from);
        booking.setServiceEndAt(to);
        booking.getDetails().add(detail);
        return booking;
    }

    @Test
    void sitterCannotAcceptTwoVisitsAtTheSameTime() {
        profiles(null);
        Booking accepted = visit("a", BookingStatus.AWAITING_PAYMENT, ServiceType.WALKING, start, start.plus(Duration.ofHours(1)));
        Booking overlapping = visit("b", BookingStatus.PENDING_SITTER, ServiceType.DROP_IN,
                start.plus(Duration.ofMinutes(30)), start.plus(Duration.ofMinutes(90)));
        Booking later = visit("c", BookingStatus.PENDING_SITTER, ServiceType.WALKING,
                start.plus(Duration.ofHours(1)), start.plus(Duration.ofHours(2)));
        when(repository.lockBySitterAndStatusIn(eq("sitter"), any())).thenReturn(List.of(accepted, overlapping, later));
        when(repository.findById("b")).thenReturn(Optional.of(overlapping));
        when(repository.findById("c")).thenReturn(Optional.of(later));

        assertStatus(HttpStatus.CONFLICT, () -> service.accept("sitter", "sitter-token", "b"));
        assertEquals(BookingStatus.PENDING_SITTER, overlapping.getStatus());
        // Đơn nối tiếp ngay sau đó thì nhận được
        assertEquals(BookingStatus.AWAITING_PAYMENT, service.accept("sitter", "sitter-token", "c").status());
    }

    @Test
    void boardingStaysDoNotBlockEachOtherOrVisits() {
        profiles(null);
        Booking stay = visit("a", BookingStatus.CONFIRMED, ServiceType.BOARDING, start, start.plus(Duration.ofDays(3)));
        Booking otherStay = visit("b", BookingStatus.PENDING_SITTER, ServiceType.BOARDING, start, start.plus(Duration.ofDays(2)));
        when(repository.lockBySitterAndStatusIn(eq("sitter"), any())).thenReturn(List.of(stay, otherStay));
        when(repository.findById("b")).thenReturn(Optional.of(otherStay));

        assertEquals(BookingStatus.AWAITING_PAYMENT, service.accept("sitter", "sitter-token", "b").status());
    }

    @Test
    void paymentConfirmsAnAcceptedBookingOnceAndTellsTheSitter() {
        Booking booking = visit("a", BookingStatus.AWAITING_PAYMENT, ServiceType.BOARDING, start, start.plus(Duration.ofDays(2)));
        booking.setCustomerName("Khách");
        when(repository.findById("a")).thenReturn(Optional.of(booking));
        when(repository.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));

        var paid = service.markPaid("a");

        assertEquals(BookingStatus.CONFIRMED, paid.status());
        assertNotNull(booking.getConfirmedAt());
        assertEquals(start.minus(Duration.ofHours(24)), booking.getFreeCancelUntil());
        verify(events).publish(eq("BOOKING_PAID"), any(), eq("sitter"), eq("Khách"));
        // Gọi lại không đổi gì và không báo thêm lần nữa
        assertEquals(BookingStatus.CONFIRMED, service.markPaid("a").status());
        verify(events, times(1)).publish(eq("BOOKING_PAID"), any(), any(), any());
    }

    @Test
    void closedBookingsCannotBePaid() {
        for (BookingStatus status : List.of(BookingStatus.PENDING_SITTER, BookingStatus.CANCELLED, BookingStatus.EXPIRED)) {
            Booking booking = visit("a", status, ServiceType.BOARDING, start, start.plus(Duration.ofDays(2)));
            when(repository.findById("a")).thenReturn(Optional.of(booking));
            assertStatus(HttpStatus.CONFLICT, () -> service.markPaid("a"));
            assertEquals(status, booking.getStatus());
        }
    }

    private Booking paidBooking(Instant freeCancelUntil) {
        Booking booking = visit("a", BookingStatus.CONFIRMED, ServiceType.BOARDING, start, start.plus(Duration.ofDays(2)));
        booking.setCustomerName("Khách");
        booking.setSitterName("Sen");
        booking.setFreeCancelUntil(freeCancelUntil);
        when(repository.findById("a")).thenReturn(Optional.of(booking));
        when(repository.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
        return booking;
    }

    @Test
    void customerCancellingAPaidBookingAsksPaymentToSettleAndTellsTheSitter() {
        Booking booking = paidBooking(start.minus(Duration.ofHours(24)));

        var cancelled = service.cancel("customer", "a", "VCB - 0123 - AN");

        assertEquals(BookingStatus.CANCELLED, cancelled.status());
        assertEquals(com.example.bookingservice.enums.CancelBy.CUSTOMER, booking.getCancelledBy());
        assertFalse(booking.getIsLateCancellation());
        verify(payments).settleCancellation("a", "CUSTOMER", "VCB - 0123 - AN");
        verify(events).publish(eq("BOOKING_CANCELLED"), any(), eq("sitter"), eq("Khách"));
    }

    @Test
    void sitterCancellingAPaidBookingIsRecordedAsLateAfterTheFreeWindow() {
        Booking booking = paidBooking(Instant.now().minusSeconds(60));

        // Người chăm gửi kèm số tài khoản cũng không được chuyển sang payment
        service.cancel("sitter", "a", "TAI-KHOAN-CUA-SITTER");
        // Khách được báo loại riêng để nhắc nhập tài khoản nhận tiền
        verify(events).publish(eq("BOOKING_CANCELLED_REFUND"), any(), eq("customer"), eq("Sen"));

        assertTrue(booking.getIsLateCancellation());
        verify(payments).settleCancellation("a", "SITTER", null);
    }

    @Test
    void ifPaymentCannotSettleTheErrorReachesTheCaller() {
        paidBooking(start.minus(Duration.ofHours(24)));
        doThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE)).when(payments).settleCancellation(any(), any(), any());

        assertStatus(HttpStatus.SERVICE_UNAVAILABLE, () -> service.cancel("customer", "a", null));
        verify(events, never()).publish(eq("BOOKING_CANCELLED"), any(), any(), any());
    }

    @Test
    void cancellingABookingThatWasNeverPaidDoesNotTouchPayment() {
        Booking booking = visit("a", BookingStatus.AWAITING_PAYMENT, ServiceType.BOARDING, start, start.plus(Duration.ofDays(2)));
        booking.setCustomerName("Khách");
        when(repository.findById("a")).thenReturn(Optional.of(booking));
        when(repository.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));

        service.cancel("customer", "a", null);

        verifyNoInteractions(payments);
    }

    @Test
    void aBookingThatAlreadyStartedCannotBeCancelled() {
        Booking booking = paidBooking(Instant.now().minusSeconds(3600));
        booking.setServiceStartAt(Instant.now().minusSeconds(60));

        assertStatus(HttpStatus.CONFLICT, () -> service.cancel("customer", "a", null));
        verifyNoInteractions(payments);
    }

    @Test
    void anAcceptedBookingExpiresWhenItIsStillUnpaidAfterTheStartTime() {
        Booking unpaid = visit("a", BookingStatus.AWAITING_PAYMENT, ServiceType.BOARDING,
                Instant.now().minus(Duration.ofHours(1)), start);
        unpaid.setPaymentExpiresAt(unpaid.getServiceStartAt());
        unpaid.setSitterName("Sen");
        when(repository.findAllByStatusAndPaymentExpiresAtBefore(eq(BookingStatus.AWAITING_PAYMENT), any()))
                .thenReturn(List.of(unpaid));

        service.expireOverdue();

        assertEquals(BookingStatus.EXPIRED, unpaid.getStatus());
        assertNotNull(unpaid.getExpiredAt());
        verify(events).publish(eq("BOOKING_PAYMENT_EXPIRED"), any(), eq("customer"), eq("Sen"));
    }

    @Test
    void aBookingPaidForRightBeforeTheStartStillHasTimeToBeConfirmed() {
        Booking justStarted = visit("a", BookingStatus.AWAITING_PAYMENT, ServiceType.BOARDING,
                Instant.now().minus(Duration.ofMinutes(5)), start);
        justStarted.setPaymentExpiresAt(justStarted.getServiceStartAt());
        when(repository.findAllByStatusAndPaymentExpiresAtBefore(any(), any())).thenReturn(List.of(justStarted));

        service.expireOverdue();

        assertEquals(BookingStatus.AWAITING_PAYMENT, justStarted.getStatus());
        verifyNoInteractions(events);
    }

    private Booking job(BookingStatus status, Instant from, Instant to) {
        Booking booking = visit("a", status, ServiceType.BOARDING, from, to);
        booking.setSitterId("sitter");
        booking.setCustomerId("customer");
        booking.setSitterName("Sen");
        booking.setServiceStartAt(from);
        booking.setServiceEndAt(to);
        when(repository.findById("a")).thenReturn(Optional.of(booking));
        when(repository.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
        return booking;
    }

    @Test
    void careCanOnlyStartShortlyBeforeTheAgreedTime() {
        Booking tomorrow = job(BookingStatus.CONFIRMED, Instant.now().plus(Duration.ofDays(1)), start);
        assertStatus(HttpStatus.CONFLICT, () -> service.start("sitter", "a"));
        assertEquals(BookingStatus.CONFIRMED, tomorrow.getStatus());

        Booking soon = job(BookingStatus.CONFIRMED, Instant.now().plus(Duration.ofMinutes(10)), start);
        assertStatus(HttpStatus.NOT_FOUND, () -> service.start("customer", "a"));
        var started = service.start("sitter", "a");

        assertEquals(BookingStatus.IN_PROGRESS, started.status());
        assertNotNull(soon.getStartedAt());
        assertNotNull(started.completeFrom());
        verify(events).publish(eq("BOOKING_STARTED"), any(), eq("customer"), eq("Sen"));
    }

    @Test
    void completingOnTheLastDaySettlesTheMoneyOnce() {
        job(BookingStatus.IN_PROGRESS, Instant.now().minus(Duration.ofDays(1)), Instant.now().plus(Duration.ofDays(3)));
        assertStatus(HttpStatus.CONFLICT, () -> service.complete("sitter", "a"));
        verifyNoInteractions(payments);

        Booking lastDay = job(BookingStatus.IN_PROGRESS, Instant.now().minus(Duration.ofDays(2)), Instant.now());
        var done = service.complete("sitter", "a");

        assertEquals(BookingStatus.COMPLETED, done.status());
        assertNotNull(lastDay.getCompletedAt());
        verify(payments).settleCompletion(any());
        verify(events).publish(eq("BOOKING_COMPLETED"), any(), eq("customer"), eq("Sen"));
        // Bấm lần nữa không chia tiền lần hai
        assertStatus(HttpStatus.CONFLICT, () -> service.complete("sitter", "a"));
    }

    @Test
    void aForgottenBookingIsClosedByTheSystem() {
        Booking forgotten = job(BookingStatus.IN_PROGRESS, Instant.now().minus(Duration.ofDays(5)),
                Instant.now().minus(Duration.ofDays(2)));
        when(repository.findAllByStatusAndServiceEndAtBefore(eq(BookingStatus.IN_PROGRESS), any()))
                .thenReturn(List.of(forgotten));

        service.completeForgotten();

        assertEquals(BookingStatus.COMPLETED, forgotten.getStatus());
        verify(payments).settleCompletion(any());
    }

    @Test
    void checkingThePaymentAgainAfterCareStartedStillReportsItAsPaid() {
        job(BookingStatus.IN_PROGRESS, Instant.now(), start);

        assertEquals(BookingStatus.IN_PROGRESS, service.markPaid("a").status());
        verify(repository, never()).saveAndFlush(any());
    }

    private static void assertStatus(HttpStatus expected, Runnable action) {
        var error = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(expected, error.getStatusCode());
    }
}
