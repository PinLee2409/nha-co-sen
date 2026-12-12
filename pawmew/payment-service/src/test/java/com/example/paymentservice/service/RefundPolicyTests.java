package com.example.paymentservice.service;

import com.example.paymentservice.enums.SettlementType;
import com.example.paymentservice.service.RefundPolicy.Actor;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class RefundPolicyTests {

    private final Instant now = Instant.parse("2099-01-10T02:00:00Z");
    private final Instant stillFree = now.plus(Duration.ofHours(5));
    private final Instant alreadyLate = now.minus(Duration.ofHours(5));

    @Test
    void customerCancellingBeforeTheDeadlineGetsEverythingBack() {
        var s = RefundPolicy.onCancel(300_000, Actor.CUSTOMER, stillFree, now);

        assertEquals(SettlementType.CANCEL_FREE, s.type());
        assertEquals(300_000, s.refund());
        assertEquals(0, s.sitterEarning());
        assertEquals(0, s.platformFee());
        assertFalse(s.late());
    }

    @Test
    void customerCancellingLateGetsHalfAndTheSitterKeepsForty() {
        var s = RefundPolicy.onCancel(300_000, Actor.CUSTOMER, alreadyLate, now);

        assertEquals(SettlementType.CANCEL_LATE, s.type());
        assertEquals(150_000, s.refund());
        assertEquals(120_000, s.sitterEarning());
        assertEquals(30_000, s.platformFee());
        assertTrue(s.late());
    }

    @Test
    void thePartsAlwaysAddUpToWhatWasPaid() {
        for (long amount : new long[]{5_000, 99_999, 100_001, 123_457, 1_000_000_007L}) {
            var s = RefundPolicy.onCancel(amount, Actor.CUSTOMER, alreadyLate, now);
            assertEquals(amount, s.refund() + s.sitterEarning() + s.platformFee(), "amount " + amount);
        }
    }

    @Test
    void sitterCancellingAlwaysRefundsTheCustomerInFull() {
        var free = RefundPolicy.onCancel(300_000, Actor.SITTER, stillFree, now);
        var late = RefundPolicy.onCancel(300_000, Actor.SITTER, alreadyLate, now);

        assertEquals(300_000, free.refund());
        assertEquals(0, free.sitterPenalty());
        assertEquals(300_000, late.refund());
        assertEquals(0, late.sitterEarning());
        assertEquals(30_000, late.sitterPenalty());
        assertEquals(SettlementType.CANCEL_LATE, late.type());
    }
}
