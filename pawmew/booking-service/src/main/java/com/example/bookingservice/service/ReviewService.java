package com.example.bookingservice.service;

import com.example.bookingservice.dto.request.review.ReviewCreationRequest;
import com.example.bookingservice.dto.request.review.UpdateReviewCustomerRequest;
import com.example.bookingservice.dto.request.review.UpdateReviewReplyRequest;
import com.example.bookingservice.model.Booking;
import com.example.bookingservice.model.Review;
import com.example.bookingservice.repository.BookingRepository;
import com.example.bookingservice.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;

    public Review createReviewRequest(ReviewCreationRequest request){
        Review review = new Review();

        Booking booking=bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn"));
        if(reviewRepository.existsByBookingId(booking.getId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn này đã được đánh giá");

        review.setBooking(booking);
        review.setReviewerId(booking.getCustomerId());
        review.setReviewerNameSnapshot(booking.getCustomerName());
        review.setSitterId(booking.getSitterId());
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        return reviewRepository.save(review);
    }

    public List<Review> getAllReview(){
        return reviewRepository.findAll();
    }

    public Review getReviewById(String reviewId){
        return reviewRepository.findById(reviewId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đánh giá"));
    }

    public Review updateReviewCustomer(String reviewId,UpdateReviewCustomerRequest request){
        Review review = getReviewById(reviewId);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setUserUpdatedAt(Instant.now());

        return reviewRepository.save(review);
    }

    public Review updateReviewReply(String reviewId,UpdateReviewReplyRequest request){
        Review review = getReviewById(reviewId);
        review.setSitterReply(request.getSitterReply());
        review.setSitterRepliedAt(Instant.now());
        review.setSitterUpdatedAt(Instant.now());
        return reviewRepository.save(review);
    }

    public void deleteReview(String reviewId){
        reviewRepository.deleteById(reviewId);
    }
}
