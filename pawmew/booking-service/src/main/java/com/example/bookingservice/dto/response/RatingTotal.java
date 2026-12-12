package com.example.bookingservice.dto.response;

// Tổng số sao và số đánh giá đang hiển thị của một người chăm
public record RatingTotal(long ratingSum, long ratingCount) {
}
