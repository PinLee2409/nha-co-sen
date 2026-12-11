package com.example.bookingservice.model;

import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.enums.CancelBy;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Booking {

    @Id
    @Column(length = 36)
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(length = 32, unique = true, nullable = false)
    private String bookingCode;

    @Column(length = 36, nullable = false)
    private String customerId;

    @Column(length = 150, nullable = false, name = "customer_name_snapshot")
    private String customerName;

    @Column(length = 20, nullable = false, name = "customer_phone_snapshot")
    private String customerPhone;

    @Column(length = 36, nullable = false)
    private String sitterId;

    @Column(length = 150, nullable = false, name = "sitter_name_snapshot")
    private String sitterName;

    @Column(length = 20, name = "sitter_phone_snapshot")
    private String sitterPhone;

    @Column(nullable = false)
    private Instant serviceStartAt;

    @Column(nullable = false)
    private Instant serviceEndAt;

    @Column(nullable = false)
    private Integer petCount;

    @Column(nullable = false)
    private Long totalAmount;

    @Column(columnDefinition = "TEXT")
    private String customerNote;

    @Builder.Default
    @Column(length = 30, nullable = false)
    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.PENDING_SITTER;

    @Column(nullable = false)
    private Instant sitterResponseDeadline;

    private Instant acceptedAt;
    private Instant paymentExpiresAt;
    private Instant confirmedAt;
    private Instant freeCancelUntil;
    private Instant startedAt;
    private Instant completedAt;
    private Instant rejectedAt;
    private Instant expiredAt;
    private Instant cancelledAt;

    @Column(length = 20)
    @Enumerated(EnumType.STRING)
    private CancelBy cancelledBy;

    @Column(columnDefinition = "TEXT")
    private String cancelReason;

    @Builder.Default    
    @Column(nullable = false)
    private Boolean isLateCancellation = false;

    @Builder.Default
    @Column(nullable = false)
    @Version
    private Long version = 0L;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
    @Builder.Default
    @OneToMany(mappedBy = "booking",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<BookingDetail> details=new ArrayList<>();

}
