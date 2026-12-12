package com.example.bookingservice.repository;

import com.example.bookingservice.dto.response.RatingTotal;
import com.example.bookingservice.model.Review;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, String> {
    boolean existsByBookingId(String bookingId);

    Optional<Review> findByBookingId(String bookingId);

    List<Review> findAllByReviewerIdOrSitterId(String reviewerId, String sitterId);

    List<Review> findTop50BySitterIdAndIsHiddenFalseOrderByCreatedAtDesc(String sitterId);

    @EntityGraph(attributePaths = "booking")
    List<Review> findTop100ByIsHiddenOrderByCreatedAtDesc(boolean isHidden);

    @Query("""
            select new com.example.bookingservice.dto.response.RatingTotal(coalesce(sum(r.rating), 0L), count(r))
            from Review r where r.sitterId = :sitterId and r.isHidden = false""")
    RatingTotal totalOf(@Param("sitterId") String sitterId);

    // Hai khách đánh giá cùng một người chăm cùng lúc thì xếp hàng, để tổng gửi sang identity không bị thiếu
    @Query(value = "select 1 from (select pg_advisory_xact_lock(hashtext(:sitterId))) as locked", nativeQuery = true)
    int lockSitter(@Param("sitterId") String sitterId);
}
