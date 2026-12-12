package com.example.paymentservice.repository;

import com.example.paymentservice.enums.RefundStatus;
import com.example.paymentservice.model.Refund;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RefundRepository extends JpaRepository<Refund, UUID> {

    @EntityGraph(attributePaths = "paymentTransaction")
    List<Refund> findAllByPayerIdOrderByRequestedAtDesc(UUID payerId);

    @EntityGraph(attributePaths = "paymentTransaction")
    List<Refund> findAllByStatusOrderByRequestedAtAsc(RefundStatus status);
}
