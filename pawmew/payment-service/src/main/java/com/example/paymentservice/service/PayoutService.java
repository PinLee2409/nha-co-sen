package com.example.paymentservice.service;

import com.example.paymentservice.dto.EarningItem;
import com.example.paymentservice.dto.Earnings;
import com.example.paymentservice.dto.Payout;
import com.example.paymentservice.enums.PayoutStatus;
import com.example.paymentservice.event.PayoutEvent;
import com.example.paymentservice.event.PaymentEventPublisher;
import com.example.paymentservice.model.PaymentTransaction;
import com.example.paymentservice.model.PayoutAccount;
import com.example.paymentservice.repository.PaymentTransactionRepository;
import com.example.paymentservice.repository.PayoutAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

// Tiền công người chăm. Hệ thống không tự chuyển tiền: admin chuyển khoản ngoài ngân hàng rồi ghi lại ở đây.
@Service
@RequiredArgsConstructor
public class PayoutService {

    private final PaymentTransactionRepository transactions;
    private final PayoutAccountRepository accounts;
    private final PaymentEventPublisher events;

    // ---------- người chăm ----------

    @Transactional(readOnly = true)
    public Earnings mine(String userId) {
        UUID sitterId = UUID.fromString(userId);
        List<PaymentTransaction> earned = transactions.findAllBySitterIdAndPayoutStatusNotOrderBySettledAtDesc(sitterId,
                PayoutStatus.NONE);
        return new Earnings(bankInfoOf(sitterId),
                total(earned.stream().filter(tx -> tx.getPayoutStatus() == PayoutStatus.UNPAID).toList()),
                total(earned.stream().filter(tx -> tx.getPayoutStatus() == PayoutStatus.PAID).toList()),
                earned.stream().map(PayoutService::item).toList());
    }

    @Transactional
    public Earnings setBankInfo(String userId, String bankInfo) {
        if (bankInfo == null || bankInfo.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nhập ngân hàng, số tài khoản và tên chủ tài khoản");
        }
        String info = bankInfo.trim();
        if (info.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thông tin tài khoản dài quá 255 ký tự");
        }
        accounts.save(new PayoutAccount(UUID.fromString(userId), info, null));
        return mine(userId);
    }

    // ---------- admin ----------

    /** UNPAID: mỗi người chăm một dòng, chờ lâu nhất đứng đầu. PAID: mỗi lần chuyển một dòng, mới nhất đứng đầu. */
    @Transactional(readOnly = true)
    public List<Payout> forAdmin(PayoutStatus status) {
        if (status == PayoutStatus.NONE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status phải là UNPAID hoặc PAID");
        }
        boolean paid = status == PayoutStatus.PAID;
        List<PaymentTransaction> found = paid
                ? transactions.findAllByPayoutStatusOrderByPayoutPaidAtDesc(status)
                : transactions.findAllByPayoutStatusOrderBySettledAtAsc(status);
        Function<PaymentTransaction, Object> group = paid
                ? tx -> Arrays.asList(tx.getSitterId(), tx.getPayoutPaidAt(), tx.getPayoutTransferRef())
                : PaymentTransaction::getSitterId;
        return found.stream()
                .collect(Collectors.groupingBy(group, LinkedHashMap::new, Collectors.toList()))
                .values().stream()
                .map(list -> payout(list, bankInfoOf(list.getFirst().getSitterId())))
                .toList();
    }

    /**
     * Admin đã chuyển khoản xong. Chỉ đánh dấu đúng những đơn admin đã thấy trên màn hình: đơn mới phát sinh
     * sau đó vẫn chờ trả, còn đơn đã trả rồi thì cả lần này bị từ chối để không ghi trùng.
     */
    @Transactional
    public Payout pay(String adminId, UUID sitterId, List<UUID> transactionIds, String transferRef) {
        if (transferRef == null || transferRef.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nhập mã chuyển khoản");
        }
        String reference = transferRef.trim();
        if (reference.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã chuyển khoản dài quá 100 ký tự");
        }
        if (transactionIds == null || transactionIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chưa chọn đơn nào để trả");
        }
        Set<UUID> wanted = new HashSet<>(transactionIds);
        List<PaymentTransaction> picked = transactions.findAllByIdIn(wanted);
        boolean stale = picked.size() != wanted.size() || picked.stream()
                .anyMatch(tx -> !tx.getSitterId().equals(sitterId) || tx.getPayoutStatus() != PayoutStatus.UNPAID);
        if (stale) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Danh sách tiền công đã thay đổi, bạn tải lại rồi xem lại");
        }
        String bankInfo = bankInfoOf(sitterId);
        if (bankInfo == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Người chăm chưa nhập tài khoản nhận tiền");
        }
        Instant now = Instant.now();
        picked.forEach(tx -> {
            tx.setPayoutStatus(PayoutStatus.PAID);
            tx.setPayoutPaidAt(now);
            tx.setPayoutTransferRef(reference);
            tx.setPayoutAdminId(UUID.fromString(adminId));
        });
        Payout done = payout(picked, bankInfo);
        events.publish(new PayoutEvent("PAYOUT_COMPLETED", UUID.randomUUID().toString(), sitterId.toString(),
                done.total(), picked.size(), reference));
        return done;
    }

    // ---------- chung ----------

    private String bankInfoOf(UUID sitterId) {
        return accounts.findById(sitterId).map(PayoutAccount::getBankInfo).orElse(null);
    }

    private static Payout payout(List<PaymentTransaction> list, String bankInfo) {
        PaymentTransaction first = list.getFirst();
        return new Payout(first.getSitterId(), bankInfo, total(list), first.getPayoutPaidAt(),
                first.getPayoutTransferRef(), list.stream().map(PayoutService::item).toList());
    }

    private static long total(List<PaymentTransaction> list) {
        return list.stream().mapToLong(PaymentTransaction::getSitterEarning).sum();
    }

    private static EarningItem item(PaymentTransaction tx) {
        return new EarningItem(tx.getId(), tx.getBookingCode(), tx.getSitterEarning(), tx.getSettlementType(),
                tx.getSettledAt(), tx.getPayoutStatus(), tx.getPayoutPaidAt(), tx.getPayoutTransferRef());
    }
}
