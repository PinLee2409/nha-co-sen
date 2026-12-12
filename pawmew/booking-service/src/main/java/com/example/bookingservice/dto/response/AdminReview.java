package com.example.bookingservice.dto.response;

import com.example.bookingservice.model.Review;

import java.time.Instant;

// Quản trị viên cần biết ai viết cho ai, đơn nào, để quyết định ẩn hay không
public record AdminReview(
        String id,
        String bookingCode,
        String reviewerName,
        String sitterName,
        int rating,
        String comment,
        String reply,
        boolean hidden,
        String hiddenReason,
        Instant createdAt) {

    public static AdminReview of(Review review) {
        return new AdminReview(review.getId(), review.getBooking().getBookingCode(), review.getReviewerNameSnapshot(),
                review.getBooking().getSitterName(), review.getRating(), review.getComment(), review.getSitterReply(),
                review.getIsHidden(), review.getHiddenReason(), review.getCreatedAt());
    }
}
