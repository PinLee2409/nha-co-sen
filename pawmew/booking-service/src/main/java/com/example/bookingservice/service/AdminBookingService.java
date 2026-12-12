package com.example.bookingservice.service;

import com.example.bookingservice.client.PaymentClient;
import com.example.bookingservice.dto.response.AdminBooking;
import com.example.bookingservice.dto.response.BookingSummary;
import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.enums.CancelBy;
import com.example.bookingservice.event.BookingEventPublisher;
import com.example.bookingservice.model.Booking;
import com.example.bookingservice.model.BookingDetail;
import com.example.bookingservice.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

// Quản trị viên xem mọi đơn và gỡ đơn bị kẹt
@Service
@RequiredArgsConstructor
public class AdminBookingService {

    public enum View {
        // Cần xử lý: quá giờ hẹn mà chưa bắt đầu. Đang mở: còn lại chưa xong. Đã đóng: 100 đơn mới đóng nhất.
        ATTENTION, OPEN, CLOSED
    }

    private static final List<BookingStatus> OPEN = List.of(BookingStatus.PENDING_SITTER,
            BookingStatus.AWAITING_PAYMENT, BookingStatus.CONFIRMED, BookingStatus.IN_PROGRESS);
    private static final List<BookingStatus> CLOSED = List.of(BookingStatus.COMPLETED, BookingStatus.REJECTED,
            BookingStatus.EXPIRED, BookingStatus.CANCELLED);
    private static final List<BookingStatus> CANCELLABLE = List.of(BookingStatus.PENDING_SITTER,
            BookingStatus.AWAITING_PAYMENT, BookingStatus.CONFIRMED);

    private final BookingRepository bookingRepository;
    private final BookingService bookingService;
    private final BookingEventPublisher events;
    private final PaymentClient payments;

    @Transactional
    public List<AdminBooking> list(View view) {
        Instant now = Instant.now();
        if (view == View.CLOSED) {
            return bookingRepository.findTop100ByStatusInOrderByUpdatedAtDesc(CLOSED).stream()
                    .map(booking -> view(booking, now))
                    .toList();
        }
        return bookingRepository.findAllByStatusInOrderByServiceStartAtAsc(OPEN).stream()
                .map(bookingService::expireIfLate)
                .filter(booking -> OPEN.contains(booking.getStatus()))
                .filter(booking -> CarePolicy.missedStart(booking, now) == (view == View.ATTENTION))
                .map(booking -> view(booking, now))
                .toList();
    }

    @Transactional(readOnly = true)
    public BookingSummary summary() {
        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");
        Instant monthStart = LocalDate.now(zone).withDayOfMonth(1).atStartOfDay(zone).toInstant();
        long stuck = bookingRepository.countByStatusAndServiceStartAtBefore(BookingStatus.CONFIRMED,
                CarePolicy.missedStartCutoff(Instant.now()));
        long completed = bookingRepository.countByStatusIn(List.of(BookingStatus.COMPLETED));
        return new BookingSummary(stuck, bookingRepository.countByStatusIn(OPEN) - stuck, completed,
                bookingRepository.countByStatusIn(CLOSED) - completed,
                bookingRepository.countByCreatedAtGreaterThanEqual(monthStart));
    }

    /** Huỷ đơn chưa bắt đầu. Đơn đã thanh toán thì khách được hoàn đủ tiền. reason chỉ quản trị viên thấy. */
    @Transactional
    public AdminBooking cancel(String bookingId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ghi lý do huỷ đơn");
        }
        Booking booking = find(bookingId);
        if (!CANCELLABLE.contains(booking.getStatus())) {
            throw conflict();
        }
        boolean paid = booking.getStatus() == BookingStatus.CONFIRMED;
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(Instant.now());
        booking.setCancelledBy(CancelBy.ADMIN);
        booking.setCancelReason(reason.trim());
        Booking saved = bookingRepository.saveAndFlush(booking);
        if (paid) {
            // Lỗi ở đây làm cả việc huỷ bị hoàn tác, không để đơn huỷ mà tiền chưa chốt
            payments.settleCancellation(saved.getId(), "ADMIN", null);
        }
        events.publish(paid ? "BOOKING_ADMIN_REFUNDED" : "BOOKING_ADMIN_CANCELLED", saved, saved.getCustomerId(),
                saved.getSitterName());
        events.publish("BOOKING_ADMIN_CANCELLED_SITTER", saved, saved.getSitterId(), saved.getCustomerName());
        return view(saved, Instant.now());
    }

    /** Đã chăm xong thật nhưng người chăm không bấm: đóng đơn và ghi tiền công. */
    @Transactional
    public AdminBooking complete(String bookingId) {
        Booking booking = find(bookingId);
        if (!canComplete(booking, Instant.now())) {
            throw conflict();
        }
        if (booking.getStartedAt() == null) {
            booking.setStartedAt(booking.getServiceStartAt());
        }
        Booking saved = bookingService.finish(booking);
        events.publish("BOOKING_ADMIN_COMPLETED_SITTER", saved, saved.getSitterId(), saved.getCustomerName());
        return view(saved, Instant.now());
    }

    private Booking find(String bookingId) {
        return bookingRepository.findById(bookingId)
                .map(bookingService::expireIfLate)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt lịch"));
    }

    private static boolean canComplete(Booking booking, Instant now) {
        boolean stuck = CarePolicy.missedStart(booking, now) || booking.getStatus() == BookingStatus.IN_PROGRESS;
        return stuck && !now.isBefore(CarePolicy.completeFrom(booking));
    }

    private static AdminBooking view(Booking b, Instant now) {
        return new AdminBooking(b.getId(), b.getBookingCode(), b.getStatus(), b.getCancelledBy(), b.getCancelReason(),
                b.getCustomerName(), b.getCustomerPhone(), b.getSitterName(), b.getSitterPhone(),
                b.getDetails().stream().map(BookingDetail::getServiceType).toList(), b.getServiceStartAt(),
                b.getServiceEndAt(), b.getTotalAmount(), CarePolicy.missedStart(b, now),
                CANCELLABLE.contains(b.getStatus()), canComplete(b, now));
    }

    private static ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Trạng thái đơn đã thay đổi, bạn tải lại trang nha");
    }
}
