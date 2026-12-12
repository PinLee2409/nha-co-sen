package com.example.paymentservice.service;

import com.example.paymentservice.client.BookingClient;
import com.example.paymentservice.dto.CancelQuote;
import com.example.paymentservice.dto.RefundView;
import com.example.paymentservice.enums.PayoutStatus;
import com.example.paymentservice.enums.PaymentStatus;
import com.example.paymentservice.enums.RefundReason;
import com.example.paymentservice.enums.RefundStatus;
import com.example.paymentservice.event.RefundEvent;
import com.example.paymentservice.event.PaymentEventPublisher;
import com.example.paymentservice.model.PaymentTransaction;
import com.example.paymentservice.model.Refund;
import com.example.paymentservice.repository.PaymentTransactionRepository;
import com.example.paymentservice.repository.RefundRepository;
import com.example.paymentservice.service.RefundPolicy.Actor;
import com.example.paymentservice.service.RefundPolicy.Settlement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefundService {

    private final PaymentTransactionRepository transactions;
    private final RefundRepository refunds;
    private final BookingClient bookings;
    private final PaymentEventPublisher events;

    // ---------- xem trước số tiền khi huỷ ----------

    @Transactional(readOnly = true)
    public CancelQuote quote(String userId, String bookingId) {
        BookingClient.Booking booking = bookings.find(bookingId)
                .orElseThrow(RefundService::bookingNotFound);
        Actor by = actorOf(userId, booking);
        PaymentTransaction paid = transactions
                .findFirstByBookingIdAndStatusOrderByCreatedAtDesc(UUID.fromString(bookingId), PaymentStatus.SUCCESS).orElse(null);
        if (paid == null) {
            return new CancelQuote(false, 0, 0, 0, 0, false, by.name());
        }
        Settlement s = RefundPolicy.onCancel(paid.getAmount(), by, booking.freeCancelUntil(), Instant.now());
        return new CancelQuote(true, paid.getAmount(), s.refund(), s.sitterEarning(), s.platformFee(), s.late(), by.name());
    }

    // ---------- chốt tiền khi huỷ (booking-service gọi) ----------

    /** Gọi lại nhiều lần vẫn an toàn: đơn đã chốt thì trả lại số liệu đã chốt. */
    @Transactional
    public CancelQuote settleCancellation(String bookingId, Actor by, String bankInfo) {
        BookingClient.Booking booking = bookings.find(bookingId).orElseThrow(RefundService::bookingNotFound);
        PaymentTransaction tx = transactions.findFirstByBookingIdAndStatus(UUID.fromString(bookingId), PaymentStatus.SUCCESS)
                .orElse(null);
        if (tx == null) {
            return new CancelQuote(false, 0, 0, 0, 0, false, by.name());
        }
        if (tx.getSettledAt() == null) {
            Settlement s = RefundPolicy.onCancel(tx.getAmount(), by, booking.freeCancelUntil(), Instant.now());
            apply(tx, s);
            if (s.refund() > 0) {
                // Tiền hoàn là của khách: người chăm huỷ thì không nhận tài khoản gửi kèm
                openRefund(tx, RefundReason.CANCELLATION, s.refund(), by == Actor.CUSTOMER ? bankInfo : null);
            }
        }
        boolean late = tx.getSettlementType() == com.example.paymentservice.enums.SettlementType.CANCEL_LATE;
        return new CancelQuote(true, tx.getAmount(), tx.getRefundAmount(), tx.getSitterEarning(), tx.getPlatformFee(),
                late, by.name());
    }

    // ---------- chốt tiền khi chăm xong (booking-service gọi) ----------

    /** Gọi lại nhiều lần vẫn an toàn: đơn đã chốt thì giữ nguyên. */
    @Transactional
    public void settleCompletion(String bookingId) {
        transactions.findFirstByBookingIdAndStatus(UUID.fromString(bookingId), PaymentStatus.SUCCESS)
                .filter(tx -> tx.getSettledAt() == null)
                .ifPresent(tx -> apply(tx, RefundPolicy.onComplete(tx.getAmount())));
    }

    private static void apply(PaymentTransaction tx, Settlement s) {
        tx.setSettlementType(s.type());
        tx.setRefundAmount(s.refund());
        tx.setPlatformFee(s.platformFee());
        tx.setSitterEarning(s.sitterEarning());
        tx.setSitterPenaltyAmount(s.sitterPenalty());
        tx.setSettledAt(Instant.now());
        tx.setPayoutStatus(s.sitterEarning() > 0 ? PayoutStatus.UNPAID : PayoutStatus.NONE);
    }

    /** Giao dịch trùng hoặc đơn đã đóng: hoàn đủ số tiền đã thu. Nằm trong giao dịch của người gọi. */
    public void refundInFull(PaymentTransaction tx, RefundReason reason) {
        tx.setRefundAmount(tx.getAmount());
        tx.setSettledAt(Instant.now());
        openRefund(tx, reason, tx.getAmount(), null);
    }

    private void openRefund(PaymentTransaction tx, RefundReason reason, long amount, String bankInfo) {
        refunds.save(Refund.builder()
                .paymentTransaction(tx)
                .bookingId(tx.getBookingId())
                .payerId(tx.getPayerId())
                .amount(amount)
                .reason(reason)
                .refundBankInfo(clean(bankInfo))
                .build());
    }

    // ---------- khách ----------

    @Transactional(readOnly = true)
    public List<RefundView> mine(String userId) {
        return refunds.findAllByPayerIdOrderByRequestedAtDesc(UUID.fromString(userId)).stream().map(RefundService::view).toList();
    }

    /** Khách nhập (hoặc sửa) tài khoản nhận hoàn tiền, khi khoản hoàn chưa được chuyển. */
    @Transactional
    public RefundView setBankInfo(String userId, UUID refundId, String bankInfo) {
        String info = clean(bankInfo);
        if (info == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nhập ngân hàng, số tài khoản và tên chủ tài khoản");
        }
        Refund refund = refunds.findById(refundId)
                .filter(r -> r.getPayerId().toString().equals(userId))
                .orElseThrow(RefundService::refundNotFound);
        if (refund.getStatus() != RefundStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Khoản hoàn này đã được xử lý");
        }
        refund.setRefundBankInfo(info);
        return view(refund);
    }

    // ---------- admin ----------

    @Transactional(readOnly = true)
    public List<RefundView> forAdmin(RefundStatus status) {
        return refunds.findAllByStatusOrderByRequestedAtAsc(status).stream().map(RefundService::view).toList();
    }

    /** Admin đã chuyển khoản xong: ghi mã giao dịch. Chưa có tài khoản nhận thì chưa hoàn được. */
    @Transactional
    public RefundView complete(String adminId, UUID refundId, String transferRef) {
        if (transferRef == null || transferRef.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nhập mã chuyển khoản");
        }
        Refund refund = refunds.findById(refundId).orElseThrow(RefundService::refundNotFound);
        if (refund.getStatus() != RefundStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Khoản hoàn này đã được xử lý");
        }
        if (refund.getRefundBankInfo() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Khách chưa nhập tài khoản nhận tiền");
        }
        refund.setStatus(RefundStatus.COMPLETED);
        refund.setTransferRef(transferRef.trim());
        refund.setAdminId(UUID.fromString(adminId));
        refund.setCompletedAt(Instant.now());
        RefundView done = view(refund);
        events.publish(new RefundEvent("REFUND_COMPLETED", refund.getId().toString(), refund.getBookingId().toString(),
                done.bookingCode(), refund.getPayerId().toString(), refund.getAmount(), refund.getTransferRef()));
        return done;
    }

    // ---------- chung ----------

    private static Actor actorOf(String userId, BookingClient.Booking booking) {
        if (userId.equals(booking.customerId())) {
            return Actor.CUSTOMER;
        }
        if (userId.equals(booking.sitterId())) {
            return Actor.SITTER;
        }
        throw bookingNotFound();
    }

    private static RefundView view(Refund r) {
        return new RefundView(r.getId(), r.getBookingId(), r.getPaymentTransaction().getBookingCode(), r.getAmount(),
                r.getReason(), r.getStatus(), r.getRefundBankInfo(), r.getTransferRef(), r.getRequestedAt(),
                r.getCompletedAt());
    }

    private static String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() > 255 ? trimmed.substring(0, 255) : trimmed;
    }

    private static ResponseStatusException bookingNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt lịch");
    }

    private static ResponseStatusException refundNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khoản hoàn tiền");
    }
}
