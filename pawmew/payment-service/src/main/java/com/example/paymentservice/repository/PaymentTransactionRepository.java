package com.example.paymentservice.repository;

import com.example.paymentservice.enums.PaymentStatus;
import com.example.paymentservice.model.PaymentTransaction;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, UUID> {

    // Khoá dòng để hai lần gọi kết quả cùng lúc không xử lý song song
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PaymentTransaction> findByVnpTxnRef(String vnpTxnRef);

    boolean existsByBookingIdAndStatus(UUID bookingId, PaymentStatus status);

    // Không khoá: dùng để xem báo giá
    Optional<PaymentTransaction> findFirstByBookingIdAndStatusOrderByCreatedAtDesc(UUID bookingId, PaymentStatus status);

    // Khoá khi chốt tiền huỷ đơn để hai lần huỷ cùng lúc không tạo hai khoản hoàn
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PaymentTransaction> findFirstByBookingIdAndStatus(UUID bookingId, PaymentStatus status);
}
