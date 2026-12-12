package com.example.bookingservice.service;

import com.example.bookingservice.client.IdentityRatingClient;
import com.example.bookingservice.dto.request.ReviewRequest;
import com.example.bookingservice.dto.response.RatingTotal;
import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.model.Booking;
import com.example.bookingservice.model.Review;
import com.example.bookingservice.repository.BookingRepository;
import com.example.bookingservice.repository.ReviewRepository;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReviewServiceTests {

    private final ReviewRepository reviews = mock(ReviewRepository.class);
    private final BookingRepository bookings = mock(BookingRepository.class);
    private final IdentityRatingClient identity = mock(IdentityRatingClient.class);
    private final ReviewService service = new ReviewService(reviews, bookings, identity, "key");

    private Booking booking(BookingStatus status) {
        Booking booking = Booking.builder().id("b1").customerId("customer").customerName("Phạm Gia Bảo")
                .sitterId("sitter").status(status).build();
        when(bookings.findById("b1")).thenReturn(Optional.of(booking));
        when(reviews.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
        when(reviews.totalOf("sitter")).thenReturn(new RatingTotal(9, 2));
        return booking;
    }

    private static void assertStatus(HttpStatus expected, Runnable action) {
        var error = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(expected, error.getStatusCode());
    }

    @Test
    void customerReviewsAFinishedBookingAndSitterRatingIsSent() {
        booking(BookingStatus.COMPLETED);

        var review = service.create("customer", "b1", new ReviewRequest(5, "  Chăm kỹ  "));

        assertEquals("Bảo", review.reviewerName());
        assertEquals("Chăm kỹ", review.comment());
        verify(identity).update("sitter", "key", new RatingTotal(9, 2));
    }

    @Test
    void onlyTheCustomerOfAFinishedUnreviewedBookingMayReview() {
        booking(BookingStatus.COMPLETED);
        assertStatus(HttpStatus.NOT_FOUND, () -> service.create("sitter", "b1", new ReviewRequest(5, null)));

        when(reviews.existsByBookingId("b1")).thenReturn(true);
        assertStatus(HttpStatus.CONFLICT, () -> service.create("customer", "b1", new ReviewRequest(5, null)));

        when(reviews.existsByBookingId("b1")).thenReturn(false);
        booking(BookingStatus.IN_PROGRESS);
        assertStatus(HttpStatus.CONFLICT, () -> service.create("customer", "b1", new ReviewRequest(5, null)));

        verify(reviews, never()).saveAndFlush(any());
    }

    @Test
    void reviewFailsWhenTheRatingCannotBeSent() {
        booking(BookingStatus.COMPLETED);
        doThrow(mock(FeignException.class)).when(identity).update(any(), any(), any());

        assertStatus(HttpStatus.SERVICE_UNAVAILABLE,
                () -> service.create("customer", "b1", new ReviewRequest(4, null)));
    }

    @Test
    void adminHidesAReviewWithAReasonAndTheRatingIsSentAgain() {
        Review review = Review.builder().id("r1").booking(booking(BookingStatus.COMPLETED)).sitterId("sitter")
                .reviewerNameSnapshot("Phạm Gia Bảo").rating(1).build();
        when(reviews.findById("r1")).thenReturn(Optional.of(review));

        assertStatus(HttpStatus.BAD_REQUEST, () -> service.hide("admin", "r1", "  "));
        verify(reviews, never()).saveAndFlush(any());

        assertEquals("Chửi bới", service.hide("admin", "r1", " Chửi bới ").hiddenReason());
        assertEquals("admin", review.getHiddenByAdminId());
        assertEquals(false, service.unhide("r1").hidden());
        verify(identity, times(2)).update("sitter", "key", new RatingTotal(9, 2));
    }

    @Test
    void onlyTheSitterMayReplyAndOnlyOnce() {
        Review review = Review.builder().booking(booking(BookingStatus.COMPLETED)).sitterId("sitter")
                .reviewerNameSnapshot("Bảo").rating(4).build();
        when(reviews.findByBookingId("b1")).thenReturn(Optional.of(review));
        when(reviews.save(review)).thenReturn(review);

        assertStatus(HttpStatus.NOT_FOUND, () -> service.reply("customer", "b1", "Cảm ơn"));
        assertEquals("Cảm ơn", service.reply("sitter", "b1", " Cảm ơn ").reply());
        assertStatus(HttpStatus.CONFLICT, () -> service.reply("sitter", "b1", "Sửa lại"));
    }
}
