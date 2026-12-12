package com.example.paymentservice.service;

import com.example.paymentservice.client.BookingClient;
import com.example.paymentservice.dto.PaymentLink;
import com.example.paymentservice.dto.PaymentResult;
import com.example.paymentservice.enums.PaymentStatus;
import com.example.paymentservice.enums.RefundReason;
import com.example.paymentservice.model.PaymentTransaction;
import com.example.paymentservice.repository.PaymentTransactionRepository;
import com.example.paymentservice.vnpay.VnpaySigner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final DateTimeFormatter VNP_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.of("Asia/Ho_Chi_Minh"));
    // VNPay nhận số tiền từ 5.000đ
    private static final long MIN_AMOUNT = 5_000;

    private final PaymentTransactionRepository transactions;
    private final BookingClient bookings;
    private final RefundService refunds;
    private final VnpaySigner signer;
    private final String tmnCode;
    private final String payUrl;
    private final String returnUrl;
    private final Duration linkTimeout;

    @Autowired
    public PaymentService(PaymentTransactionRepository transactions, BookingClient bookings, RefundService refunds,
                          @Value("${vnpay.tmn-code:}") String tmnCode,
                          @Value("${vnpay.hash-secret:}") String hashSecret,
                          @Value("${vnpay.pay-url}") String payUrl,
                          @Value("${vnpay.return-url}") String returnUrl,
                          @Value("${vnpay.link-timeout}") Duration linkTimeout) {
        this.transactions = transactions;
        this.bookings = bookings;
        this.refunds = refunds;
        this.signer = new VnpaySigner(hashSecret);
        this.tmnCode = tmnCode;
        this.payUrl = payUrl;
        this.returnUrl = returnUrl;
        this.linkTimeout = linkTimeout;
    }

    /** Tạo link thanh toán cho đơn của khách. Số tiền lấy từ đơn, không nhận từ client. */
    @Transactional
    public PaymentLink start(String userId, String bookingId, String clientIp) {
        if (tmnCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Chưa cấu hình cổng thanh toán VNPay");
        }
        BookingClient.Booking booking = bookings.find(bookingId)
                .filter(b -> b.customerId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt lịch"));
        if (!"AWAITING_PAYMENT".equals(booking.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CONFIRMED".equals(booking.status())
                    ? "Đơn này đã thanh toán rồi" : "Đơn này chưa tới bước thanh toán hoặc đã đóng");
        }
        Instant now = Instant.now();
        if (booking.paymentExpiresAt() != null && !booking.paymentExpiresAt().isAfter(now)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn đã quá hạn thanh toán");
        }
        if (booking.totalAmount() < MIN_AMOUNT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đơn dưới 5.000đ, VNPay chưa nhận thanh toán");
        }

        Instant expiresAt = now.plus(linkTimeout);
        if (booking.paymentExpiresAt() != null && booking.paymentExpiresAt().isBefore(expiresAt)) {
            expiresAt = booking.paymentExpiresAt();
        }
        // Mỗi lần bấm thanh toán là một mã giao dịch mới
        String txnRef = booking.bookingCode().replaceAll("[^A-Za-z0-9]", "") + now.toEpochMilli();
        transactions.save(PaymentTransaction.builder()
                .bookingId(UUID.fromString(booking.id()))
                .bookingCode(booking.bookingCode())
                .payerId(UUID.fromString(userId))
                .sitterId(UUID.fromString(booking.sitterId()))
                .amount(booking.totalAmount())
                .vnpTxnRef(txnRef)
                .linkExpiresAt(expiresAt)
                .build());

        Map<String, String> fields = new TreeMap<>();
        fields.put("vnp_Version", "2.1.0");
        fields.put("vnp_Command", "pay");
        fields.put("vnp_TmnCode", tmnCode);
        fields.put("vnp_Amount", String.valueOf(booking.totalAmount() * 100));
        fields.put("vnp_CreateDate", VNP_TIME.format(now));
        fields.put("vnp_ExpireDate", VNP_TIME.format(expiresAt));
        fields.put("vnp_CurrCode", "VND");
        fields.put("vnp_IpAddr", clientIp);
        fields.put("vnp_Locale", "vn");
        fields.put("vnp_OrderInfo", "Thanh toan don " + booking.bookingCode());
        fields.put("vnp_OrderType", "other");
        fields.put("vnp_ReturnUrl", returnUrl);
        fields.put("vnp_TxnRef", txnRef);
        return new PaymentLink(payUrl + "?" + signer.signedQuery(fields));
    }

    /**
     * Xử lý khách quay về từ VNPay. Gọi lại nhiều lần vẫn an toàn: giao dịch đã xử lý chỉ được báo lại kết quả
     * (và thử xác nhận đơn tiếp nếu lần trước chưa liên lạc được booking-service).
     */
    @Transactional
    public PaymentResult handleReturn(Map<String, String> params) {
        if (!signer.verify(params)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kết quả thanh toán không hợp lệ");
        }
        PaymentTransaction tx = transactions.findByVnpTxnRef(params.getOrDefault("vnp_TxnRef", ""))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giao dịch"));
        if (!String.valueOf(tx.getAmount() * 100).equals(params.get("vnp_Amount"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Số tiền không khớp với giao dịch");
        }
        String bookingId = tx.getBookingId().toString();

        if (tx.getStatus() == PaymentStatus.SUCCESS) {
            return result(tx, bookings.markPaid(bookingId) == BookingClient.PaidResult.CONFIRMED);
        }
        if (tx.getStatus() != PaymentStatus.PENDING) {
            return result(tx, false);
        }

        boolean paid = "00".equals(params.get("vnp_ResponseCode")) && "00".equals(params.get("vnp_TransactionStatus"));
        if (!paid) {
            tx.setStatus(PaymentStatus.FAILED);
            return result(tx, false);
        }
        tx.setTransactionNo(params.get("vnp_TransactionNo"));
        tx.setPaidAt(Instant.now());
        // Mỗi đơn chỉ nhận một giao dịch thành công
        if (transactions.existsByBookingIdAndStatus(tx.getBookingId(), PaymentStatus.SUCCESS)) {
            tx.setStatus(PaymentStatus.DUPLICATE);
            refunds.refundInFull(tx, RefundReason.DUPLICATE);
            return result(tx, false);
        }
        BookingClient.PaidResult confirmed = bookings.markPaid(bookingId);
        if (confirmed == BookingClient.PaidResult.REJECTED) {
            // Khách trả tiền nhưng đơn đã bị huỷ hoặc hết hạn: giữ lại để người quản trị hoàn tiền
            tx.setStatus(PaymentStatus.ORPHANED);
            refunds.refundInFull(tx, RefundReason.ORPHANED);
            log.warn("Giao dịch {} của đơn {} đã thu tiền nhưng đơn không còn chờ thanh toán", tx.getVnpTxnRef(), tx.getBookingCode());
            return result(tx, false);
        }
        tx.setStatus(PaymentStatus.SUCCESS);
        if (confirmed == BookingClient.PaidResult.UNREACHABLE) {
            log.error("Giao dịch {} đã thu tiền nhưng chưa xác nhận được đơn {}; gọi lại kết quả để thử tiếp",
                    tx.getVnpTxnRef(), tx.getBookingCode());
        }
        return result(tx, confirmed == BookingClient.PaidResult.CONFIRMED);
    }

    private PaymentResult result(PaymentTransaction tx, boolean confirmed) {
        String message = switch (tx.getStatus()) {
            case SUCCESS -> confirmed ? "Thanh toán thành công, đơn đã được xác nhận."
                    : "VNPay đã nhận tiền, đơn đang được cập nhật. Bạn tải lại trang Lịch của tôi sau ít phút.";
            case FAILED -> "Thanh toán chưa hoàn tất, bạn chưa bị trừ tiền. Bạn có thể thử lại.";
            case DUPLICATE -> "Đơn này đã được thanh toán bằng giao dịch khác. Khoản vừa rồi sẽ được hoàn lại.";
            case ORPHANED -> "Đơn đã đóng nên không xác nhận được. Khoản tiền sẽ được hoàn lại cho bạn.";
            case PENDING -> "Giao dịch đang chờ xử lý.";
        };
        return new PaymentResult(tx.getStatus().name(), tx.getBookingId().toString(), tx.getBookingCode(), confirmed, message);
    }
}
