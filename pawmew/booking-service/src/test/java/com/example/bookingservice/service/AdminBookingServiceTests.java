package com.example.bookingservice.service;

import com.example.bookingservice.client.IdentityPetClient;
import com.example.bookingservice.client.PaymentClient;
import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.enums.CancelBy;
import com.example.bookingservice.event.BookingEventPublisher;
import com.example.bookingservice.mapper.BookingMapper;
import com.example.bookingservice.model.Booking;
import com.example.bookingservice.repository.BookingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AdminBookingServiceTests {

    private final BookingRepository repository = mock(BookingRepository.class);
    private final BookingEventPublisher events = mock(BookingEventPublisher.class);
    private final PaymentClient payments = mock(PaymentClient.class);
    private final AdminBookingService service = new AdminBookingService(repository,
            new BookingService(repository, mock(IdentityPetClient.class), new BookingMapper(), events, payments,
                    TransactionOperations.withoutTransaction()),
            events, payments);

    private Booking booking(String id, BookingStatus status, Instant from) {
        Booking booking = Booking.builder().id(id).bookingCode("PM-" + id).customerId("customer").customerName("Khách")
                .sitterId("sitter").sitterName("Người chăm").status(status).serviceStartAt(from)
                .serviceEndAt(from.plus(Duration.ofHours(1))).sitterResponseDeadline(from).paymentExpiresAt(from)
                .totalAmount(300_000L).build();
        when(repository.findById(id)).thenReturn(Optional.of(booking));
        when(repository.saveAndFlush(booking)).thenReturn(booking);
        return booking;
    }

    private static Instant hoursAgo(int hours) {
        return Instant.now().minus(Duration.ofHours(hours));
    }

    private static void assertStatus(HttpStatus expected, Runnable action) {
        var error = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(expected, error.getStatusCode());
    }

    @Test
    void onlyPaidBookingsThatMissedTheirStartNeedAttention() {
        var missed = booking("missed", BookingStatus.CONFIRMED, hoursAgo(2));
        var coming = booking("coming", BookingStatus.CONFIRMED, Instant.now().plus(Duration.ofDays(1)));
        var caring = booking("caring", BookingStatus.IN_PROGRESS, hoursAgo(1));
        when(repository.findAllByStatusInOrderByServiceStartAtAsc(any())).thenReturn(List.of(missed, caring, coming));

        var attention = service.list(AdminBookingService.View.ATTENTION);
        var open = service.list(AdminBookingService.View.OPEN);

        assertEquals(List.of("missed"), attention.stream().map(b -> b.id()).toList());
        assertTrue(attention.getFirst().canCancel());
        assertTrue(attention.getFirst().canComplete());
        assertEquals(List.of("caring", "coming"), open.stream().map(b -> b.id()).toList());
    }

    @Test
    void theSummaryCountsStuckBookingsApartFromOtherOpenOnes() {
        when(repository.countByStatusAndServiceStartAtBefore(eq(BookingStatus.CONFIRMED), any())).thenReturn(2L);
        when(repository.countByStatusIn(any())).thenAnswer(call -> {
            java.util.Collection<BookingStatus> statuses = call.getArgument(0);
            if (statuses.contains(BookingStatus.CONFIRMED)) return 7L;
            return statuses.size() == 1 ? 4L : 10L;
        });

        var summary = service.summary();

        assertEquals(2, summary.needsAttention());
        assertEquals(5, summary.open());
        assertEquals(4, summary.completed());
        assertEquals(6, summary.dropped());
    }

    @Test
    void cancellingAPaidBookingRefundsInFullAndTellsBothSides() {
        var booking = booking("1", BookingStatus.CONFIRMED, hoursAgo(2));

        service.cancel("1", "  Người chăm không tới  ");

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(CancelBy.ADMIN, booking.getCancelledBy());
        assertEquals("Người chăm không tới", booking.getCancelReason());
        verify(payments).settleCancellation("1", "ADMIN", null);
        verify(events).publish(eq("BOOKING_ADMIN_REFUNDED"), eq(booking), eq("customer"), any());
        verify(events).publish(eq("BOOKING_ADMIN_CANCELLED_SITTER"), eq(booking), eq("sitter"), any());
    }

    @Test
    void cancellingNeedsAReasonAndCareThatHasNotStarted() {
        booking("1", BookingStatus.IN_PROGRESS, hoursAgo(2));
        booking("2", BookingStatus.CONFIRMED, hoursAgo(2));

        assertStatus(HttpStatus.CONFLICT, () -> service.cancel("1", "lý do"));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.cancel("2", " "));
        verifyNoInteractions(payments);
    }

    @Test
    void completingAForgottenStartPaysTheSitter() {
        var booking = booking("1", BookingStatus.CONFIRMED, hoursAgo(2));

        service.complete("1");

        assertEquals(BookingStatus.COMPLETED, booking.getStatus());
        assertEquals(booking.getServiceStartAt(), booking.getStartedAt());
        verify(payments).settleCompletion("1");
        verify(events).publish(eq("BOOKING_ADMIN_COMPLETED_SITTER"), eq(booking), eq("sitter"), any());
    }

    @Test
    void aBookingWhoseTimeHasNotComeCannotBeMarkedDone() {
        booking("1", BookingStatus.CONFIRMED, Instant.now().plus(Duration.ofDays(1)));

        assertStatus(HttpStatus.CONFLICT, () -> service.complete("1"));
        verifyNoInteractions(payments);
    }
}
