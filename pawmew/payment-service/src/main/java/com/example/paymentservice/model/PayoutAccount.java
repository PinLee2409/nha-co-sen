package com.example.paymentservice.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payout_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PayoutAccount {

    @Id
    private UUID sitterId;

    @Column(length = 255, nullable = false)
    private String bankInfo;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}
