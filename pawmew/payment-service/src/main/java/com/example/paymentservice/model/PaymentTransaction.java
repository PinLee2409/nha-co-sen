package com.example.paymentservice.model;

import com.example.paymentservice.enums.PaymentMethod;
import com.example.paymentservice.enums.PaymentStatus;
import com.example.paymentservice.enums.PayoutStatus;
import com.example.paymentservice.enums.SettlementType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Tham chiếu logic sang booking-service và identity-pet-service
    @Column(nullable = false)
    private UUID bookingId;

    @Column(length = 32, nullable = false)
    private String bookingCode;

    @Column(nullable = false)
    private UUID payerId;

    @Column(nullable = false)
    private UUID sitterId;

    @Column(nullable = false)
    private Long amount;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private PaymentMethod paymentMethod = PaymentMethod.VNPAY;

    @Column(length = 100, nullable = false, unique = true)
    private String vnpTxnRef;

    @Column(length = 100, unique = true)
    private String transactionNo;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    private Instant linkExpiresAt;
    private Instant paidAt;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private SettlementType settlementType;

    @Builder.Default
    @Column(nullable = false)
    private Long refundAmount = 0L;

    @Builder.Default
    @Column(nullable = false)
    private Long platformFee = 0L;

    @Builder.Default
    @Column(nullable = false)
    private Long sitterEarning = 0L;

    @Builder.Default
    @Column(nullable = false)
    private Long sitterPenaltyAmount = 0L;

    private Instant settledAt;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private PayoutStatus payoutStatus = PayoutStatus.NONE;

    private Instant payoutPaidAt;

    @Column(length = 100)
    private String payoutTransferRef;

    private UUID payoutAdminId;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}
