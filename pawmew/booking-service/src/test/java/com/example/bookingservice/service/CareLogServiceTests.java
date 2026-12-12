package com.example.bookingservice.service;

import com.example.bookingservice.dto.request.CareLogRequest;
import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.enums.CareActivityType;
import com.example.bookingservice.model.Booking;
import com.example.bookingservice.model.JobCareLog;
import com.example.bookingservice.repository.BookingRepository;
import com.example.bookingservice.repository.JobCareLogRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CareLogServiceTests {

    private final JobCareLogRepository logs = mock(JobCareLogRepository.class);
    private final BookingRepository bookings = mock(BookingRepository.class);
    private final CareLogService service = new CareLogService(logs, bookings);
    private final CareLogRequest meal = new CareLogRequest(CareActivityType.FEED, "  Ăn hết  ");

    private void booking(BookingStatus status) {
        Booking booking = Booking.builder().id("b1").customerId("customer").sitterId("sitter").status(status).build();
        when(bookings.findById("b1")).thenReturn(Optional.of(booking));
        when(logs.saveAndFlush(any(JobCareLog.class))).thenAnswer(call -> call.getArgument(0));
    }

    private static void assertStatus(HttpStatus expected, Runnable action) {
        var error = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(expected, error.getStatusCode());
    }

    @Test
    void onlyTheSitterWritesAndOnlyWhileCaring() {
        booking(BookingStatus.CONFIRMED);
        assertStatus(HttpStatus.CONFLICT, () -> service.add("sitter", "b1", meal));

        booking(BookingStatus.IN_PROGRESS);
        assertStatus(HttpStatus.NOT_FOUND, () -> service.add("customer", "b1", meal));
        verify(logs, never()).saveAndFlush(any());

        assertEquals("Ăn hết", service.add("sitter", "b1", meal).description());
    }

    @Test
    void onlyTheTwoSidesOfTheBookingCanRead() {
        booking(BookingStatus.COMPLETED);

        service.list("customer", "b1");
        service.list("sitter", "b1");
        assertStatus(HttpStatus.NOT_FOUND, () -> service.list("someone", "b1"));
    }
}
