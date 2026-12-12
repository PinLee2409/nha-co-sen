package com.example.paymentservice.repository;

import com.example.paymentservice.dto.Tally;
import com.example.paymentservice.enums.RefundStatus;
import com.example.paymentservice.model.Refund;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface RefundRepository extends JpaRepository<Refund, UUID> {

    @EntityGraph(attributePaths = "paymentTransaction")
    List<Refund> findAllByPayerIdOrderByRequestedAtDesc(UUID payerId);

    @EntityGraph(attributePaths = "paymentTransaction")
    List<Refund> findAllByStatusOrderByRequestedAtAsc(RefundStatus status);

    // Khoản còn chờ hoàn, cho trang tổng quan
    @Query("""
            select new com.example.paymentservice.dto.Tally(count(r), coalesce(sum(r.amount), 0L))
            from Refund r where r.status = com.example.paymentservice.enums.RefundStatus.PENDING
            """)
    Tally pendingTally();
}
