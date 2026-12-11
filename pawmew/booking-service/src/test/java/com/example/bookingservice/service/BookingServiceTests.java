package com.example.bookingservice.service;

import com.example.bookingservice.client.IdentityPetClient;
import com.example.bookingservice.dto.request.BookingCreationRequest;
import com.example.bookingservice.dto.request.BookingCreationRequest.BookingDetailRequest;
import com.example.bookingservice.dto.request.BookingCreationRequest.BookingPetRequest;
import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.enums.ServiceType;
import com.example.bookingservice.enums.VaccinationStatus;
import com.example.bookingservice.mapper.BookingMapper;
import com.example.bookingservice.model.Booking;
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
import static org.mockito.Mockito.*;

class BookingServiceTests {

    private final BookingRepository repository = mock(BookingRepository.class);
    private final IdentityPetClient identity = mock(IdentityPetClient.class);
    private final BookingService service = new BookingService(repository, identity, new BookingMapper());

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

        assertEquals(300_000L, created.totalAmount());
        assertEquals(BookingStatus.PENDING_SITTER, created.status());
        assertNull(created.sitterPhone());
        assertNull(created.details().get(0).serviceAddress());

        var saved = org.mockito.ArgumentCaptor.forClass(Booking.class);
        verify(repository).save(saved.capture());
        when(repository.findById("id")).thenReturn(Optional.of(saved.getValue()));
        var accepted = service.accept("sitter", "sitter-token", "id");

        assertEquals(BookingStatus.AWAITING_PAYMENT, accepted.status());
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
        assertStatus(HttpStatus.NOT_FOUND, () -> service.cancel("stranger", "id"));
    }

    private static void assertStatus(HttpStatus expected, Runnable action) {
        var error = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(expected, error.getStatusCode());
    }
}
