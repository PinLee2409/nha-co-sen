package com.example.bookingservice.dto.response;

import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.enums.CancelBy;
import com.example.bookingservice.enums.ServiceType;

import java.time.Instant;
import java.util.List;

/**
 * Đơn như quản trị viên thấy: đủ liên lạc của hai bên để gọi hỏi.
 * missedStart: đã qua giờ hẹn mà chưa bắt đầu. canCancel, canComplete: nút nào được bấm lúc này.
 */
public record AdminBooking(String id, String bookingCode, BookingStatus status, CancelBy cancelledBy,
                           String cancelReason, String customerName, String customerPhone, String sitterName,
                           String sitterPhone, List<ServiceType> serviceTypes, Instant serviceStartAt,
                           Instant serviceEndAt, Long totalAmount, boolean missedStart, boolean canCancel,
                           boolean canComplete) {
}
