package com.example.bookingservice.service;

import com.example.bookingservice.dto.request.CareLogRequest;
import com.example.bookingservice.dto.response.CareLogResponse;
import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.model.Booking;
import com.example.bookingservice.model.JobCareLog;
import com.example.bookingservice.repository.BookingRepository;
import com.example.bookingservice.repository.JobCareLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// Nhật ký chăm: người chăm ghi trong lúc chăm, khách đọc. Đã gửi thì không sửa, không xoá.
@Service
@RequiredArgsConstructor
public class CareLogService {

    private final JobCareLogRepository logs;
    private final BookingRepository bookings;

    // Chỉ khách và người chăm của đơn xem được
    @Transactional(readOnly = true)
    public List<CareLogResponse> list(String userId, String bookingId) {
        Booking booking = find(bookingId);
        if (!booking.getCustomerId().equals(userId) && !booking.getSitterId().equals(userId)) {
            throw notFound();
        }
        return of(bookingId);
    }

    // Quản trị viên đọc khi xử lý khiếu nại
    @Transactional(readOnly = true)
    public List<CareLogResponse> listForAdmin(String bookingId) {
        find(bookingId);
        return of(bookingId);
    }

    @Transactional
    public CareLogResponse add(String sitterId, String bookingId, CareLogRequest request) {
        Booking booking = find(bookingId);
        if (!booking.getSitterId().equals(sitterId)) {
            throw notFound();
        }
        if (booking.getStatus() != BookingStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Chỉ ghi nhật ký được khi đang chăm bé");
        }
        // saveAndFlush để giờ ghi có ngay trong câu trả lời
        return CareLogResponse.of(logs.saveAndFlush(JobCareLog.builder()
                .booking(booking)
                .sitterId(sitterId)
                .activityType(request.activityType())
                .description(request.description().trim())
                .build()));
    }

    private List<CareLogResponse> of(String bookingId) {
        return logs.findAllByBookingIdOrderByLoggedAtAsc(bookingId).stream().map(CareLogResponse::of).toList();
    }

    private Booking find(String bookingId) {
        return bookings.findById(bookingId).orElseThrow(CareLogService::notFound);
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn");
    }
}
