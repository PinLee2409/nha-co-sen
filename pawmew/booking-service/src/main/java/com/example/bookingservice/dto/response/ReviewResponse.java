package com.example.bookingservice.dto.response;

import com.example.bookingservice.model.Review;

import java.time.Instant;

// Trang người chăm là công khai nên chỉ đưa tên gọi của khách, không đưa họ tên đầy đủ hay thông tin đơn
public record ReviewResponse(
        String bookingId,
        int rating,
        String comment,
        String reply,
        String reviewerName,
        boolean hidden,
        Instant createdAt) {

    public static ReviewResponse of(Review review) {
        String[] name = review.getReviewerNameSnapshot().trim().split("\\s+");
        return new ReviewResponse(review.getBooking().getId(), review.getRating(), review.getComment(),
                review.getSitterReply(), name[name.length - 1], review.getIsHidden(), review.getCreatedAt());
    }
}
