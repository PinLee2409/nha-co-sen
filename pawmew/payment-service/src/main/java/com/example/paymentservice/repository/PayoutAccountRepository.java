package com.example.paymentservice.repository;

import com.example.paymentservice.model.PayoutAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PayoutAccountRepository extends JpaRepository<PayoutAccount, UUID> {
}
