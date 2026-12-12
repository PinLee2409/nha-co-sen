package com.example.bookingservice.service;

import com.example.bookingservice.client.IdentityRatingClient;
import com.example.bookingservice.dto.request.ReviewRequest;
import com.example.bookingservice.dto.response.AdminReview;
import com.example.bookingservice.dto.response.ReviewResponse;
import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.model.Booking;
import com.example.bookingservice.model.Review;
import com.example.bookingservice.repository.BookingRepository;
import com.example.bookingservice.repository.ReviewRepository;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviews;
    private final BookingRepository bookings;
    private final IdentityRatingClient identity;
    private final String apiKey;

    public ReviewService(ReviewRepository reviews, BookingRepository bookings, IdentityRatingClient identity,
                         @Value("${internal.api-key:}") String apiKey) {
        this.reviews = reviews;
        this.bookings = bookings;
        this.identity = identity;
        this.apiKey = apiKey;
    }

    // Đánh giá mình đã viết và đánh giá khách viết về mình
    @Transactional(readOnly = true)
    public List<ReviewResponse> mine(String userId) {
        return reviews.findAllByReviewerIdOrSitterId(userId, userId).stream().map(ReviewResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> ofSitter(String sitterId) {
        return reviews.findTop50BySitterIdAndIsHiddenFalseOrderByCreatedAtDesc(sitterId).stream()
                .map(ReviewResponse::of).toList();
    }

    // Chỉ khách của đơn đã chăm xong, mỗi đơn một lần
    @Transactional
    public ReviewResponse create(String userId, String bookingId, ReviewRequest request) {
        Booking booking = bookings.findById(bookingId)
                .filter(found -> found.getCustomerId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn"));
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Chăm xong mới đánh giá được nha");
        }
        if (reviews.existsByBookingId(bookingId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn này đã được đánh giá");
        }

        reviews.lockSitter(booking.getSitterId());
        Review review = reviews.saveAndFlush(Review.builder()
                .booking(booking)
                .reviewerId(booking.getCustomerId())
                .reviewerNameSnapshot(booking.getCustomerName())
                .sitterId(booking.getSitterId())
                .rating(request.rating())
                .comment(trimToNull(request.comment()))
                .build());
        sendRating(booking.getSitterId());
        return ReviewResponse.of(review);
    }

    // Người chăm của đơn được trả lời một lần
    @Transactional
    public ReviewResponse reply(String userId, String bookingId, String text) {
        Review review = reviews.findByBookingId(bookingId)
                .filter(found -> found.getSitterId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đánh giá"));
        if (review.getSitterReply() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bạn đã trả lời đánh giá này rồi");
        }
        review.setSitterReply(text.trim());
        review.setSitterRepliedAt(Instant.now());
        return ReviewResponse.of(reviews.save(review));
    }

    // Quản trị: 100 đánh giá mới nhất đang hiện, hoặc đang bị ẩn
    @Transactional(readOnly = true)
    public List<AdminReview> forAdmin(boolean hidden) {
        return reviews.findTop100ByIsHiddenOrderByCreatedAtDesc(hidden).stream().map(AdminReview::of).toList();
    }

    /** Ẩn khỏi trang công khai và bỏ khỏi điểm trung bình. Không xoá, hiện lại được. reason chỉ quản trị viên thấy. */
    @Transactional
    public AdminReview hide(String adminId, String reviewId, String reason) {
        if (reason == null || reason.isBlank() || reason.length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ghi lý do ẩn, tối đa 500 ký tự");
        }
        return setHidden(reviewId, true, reason.trim(), adminId);
    }

    @Transactional
    public AdminReview unhide(String reviewId) {
        return setHidden(reviewId, false, null, null);
    }

    private AdminReview setHidden(String reviewId, boolean hidden, String reason, String adminId) {
        Review review = reviews.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đánh giá"));
        reviews.lockSitter(review.getSitterId());
        review.setIsHidden(hidden);
        review.setHiddenReason(reason);
        review.setHiddenByAdminId(adminId);
        reviews.saveAndFlush(review);
        sendRating(review.getSitterId());
        return AdminReview.of(review);
    }

    // Gửi cả tổng chứ không gửi phần cộng thêm, nên gửi lại bao nhiêu lần cũng đúng.
    // Lỗi thì ném 503 để thay đổi không được lưu, người dùng bấm lại sau.
    private void sendRating(String sitterId) {
        try {
            identity.update(sitterId, apiKey, reviews.totalOf(sitterId));
        } catch (FeignException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Chưa cập nhật được điểm người chăm, bạn thử lại sau nha");
        }
    }

    private static String trimToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
