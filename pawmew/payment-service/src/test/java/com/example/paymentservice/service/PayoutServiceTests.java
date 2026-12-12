package com.example.paymentservice.service;

import com.example.paymentservice.enums.PayoutStatus;
import com.example.paymentservice.enums.SettlementType;
import com.example.paymentservice.event.PaymentEventPublisher;
import com.example.paymentservice.event.PayoutEvent;
import com.example.paymentservice.model.PaymentTransaction;
import com.example.paymentservice.model.PayoutAccount;
import com.example.paymentservice.repository.PaymentTransactionRepository;
import com.example.paymentservice.repository.PayoutAccountRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PayoutServiceTests {

    private final PaymentTransactionRepository transactions = mock(PaymentTransactionRepository.class);
    private final PayoutAccountRepository accounts = mock(PayoutAccountRepository.class);
    private final PaymentEventPublisher events = mock(PaymentEventPublisher.class);
    private final PayoutService service = new PayoutService(transactions, accounts, events);

    private final UUID sitter = UUID.randomUUID();
    private final UUID admin = UUID.randomUUID();

    private PaymentTransaction earned(long amount, PayoutStatus status) {
        return PaymentTransaction.builder().id(UUID.randomUUID()).bookingCode("PM-" + amount).sitterId(sitter)
                .sitterEarning(amount).settlementType(SettlementType.COMPLETED).settledAt(Instant.now())
                .payoutStatus(status).build();
    }

    private void hasBankInfo() {
        when(accounts.findById(sitter)).thenReturn(Optional.of(new PayoutAccount(sitter, "VCB - 0123 - AN", null)));
    }

    private HttpStatus failure(List<UUID> ids, String reference) {
        var error = assertThrows(ResponseStatusException.class,
                () -> service.pay(admin.toString(), sitter, ids, reference));
        return HttpStatus.valueOf(error.getStatusCode().value());
    }

    @Test
    void payingMarksExactlyTheChosenEarningsAndTellsTheSitter() {
        hasBankInfo();
        var first = earned(270_000, PayoutStatus.UNPAID);
        var second = earned(120_000, PayoutStatus.UNPAID);
        when(transactions.findAllByIdIn(Set.of(first.getId(), second.getId()))).thenReturn(List.of(first, second));

        var done = service.pay(admin.toString(), sitter, List.of(first.getId(), second.getId()), "  FT123  ");

        assertEquals(390_000, done.total());
        for (var tx : List.of(first, second)) {
            assertEquals(PayoutStatus.PAID, tx.getPayoutStatus());
            assertEquals("FT123", tx.getPayoutTransferRef());
            assertEquals(admin, tx.getPayoutAdminId());
            assertNotNull(tx.getPayoutPaidAt());
        }
        var sent = ArgumentCaptor.forClass(PayoutEvent.class);
        verify(events).publish(sent.capture());
        assertEquals(sitter.toString(), sent.getValue().recipientUserId());
        assertEquals(390_000, sent.getValue().amount());
        assertEquals(2, sent.getValue().bookingCount());
    }

    @Test
    void anEarningAlreadyPaidRejectsTheWholeRequest() {
        hasBankInfo();
        var waiting = earned(270_000, PayoutStatus.UNPAID);
        var paid = earned(120_000, PayoutStatus.PAID);
        when(transactions.findAllByIdIn(Set.of(waiting.getId(), paid.getId()))).thenReturn(List.of(waiting, paid));

        assertEquals(HttpStatus.CONFLICT, failure(List.of(waiting.getId(), paid.getId()), "FT1"));
        assertEquals(PayoutStatus.UNPAID, waiting.getPayoutStatus());
        verifyNoInteractions(events);
    }

    @Test
    void anotherSittersEarningCannotBeSlippedIn() {
        hasBankInfo();
        var other = earned(270_000, PayoutStatus.UNPAID);
        other.setSitterId(UUID.randomUUID());
        when(transactions.findAllByIdIn(Set.of(other.getId()))).thenReturn(List.of(other));

        assertEquals(HttpStatus.CONFLICT, failure(List.of(other.getId()), "FT1"));
        assertEquals(PayoutStatus.UNPAID, other.getPayoutStatus());
    }

    @Test
    void cannotPayWithoutABankAccountOrAReference() {
        var waiting = earned(270_000, PayoutStatus.UNPAID);
        when(transactions.findAllByIdIn(Set.of(waiting.getId()))).thenReturn(List.of(waiting));

        assertEquals(HttpStatus.CONFLICT, failure(List.of(waiting.getId()), "FT1"));
        assertEquals(HttpStatus.BAD_REQUEST, failure(List.of(waiting.getId()), " "));
        assertEquals(HttpStatus.BAD_REQUEST, failure(List.of(), "FT1"));
        assertEquals(PayoutStatus.UNPAID, waiting.getPayoutStatus());
    }

    @Test
    void theAdminListGroupsWaitingEarningsBySitter() {
        var first = earned(270_000, PayoutStatus.UNPAID);
        var second = earned(120_000, PayoutStatus.UNPAID);
        var other = earned(90_000, PayoutStatus.UNPAID);
        other.setSitterId(UUID.randomUUID());
        when(transactions.findAllByPayoutStatusOrderBySettledAtAsc(PayoutStatus.UNPAID))
                .thenReturn(List.of(first, other, second));
        when(accounts.findById(any())).thenReturn(Optional.empty());

        var list = service.forAdmin(PayoutStatus.UNPAID);

        assertEquals(2, list.size());
        assertEquals(sitter, list.getFirst().sitterId());
        assertEquals(390_000, list.getFirst().total());
        assertEquals(2, list.getFirst().items().size());
        assertNull(list.getFirst().bankInfo());
    }
}
