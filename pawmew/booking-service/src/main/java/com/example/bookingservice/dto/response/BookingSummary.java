package com.example.bookingservice.dto.response;

/**
 * Số đơn cho trang tổng quan. needsAttention, open: đơn chưa xong (hai nhóm không đè nhau).
 * completed, dropped: đã đóng (dropped gồm huỷ, từ chối, hết hạn). createdThisMonth: đơn mới trong tháng này.
 */
public record BookingSummary(long needsAttention, long open, long completed, long dropped, long createdThisMonth) {
}
