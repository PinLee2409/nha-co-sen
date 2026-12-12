package com.example.notificationservice.service;

import com.example.notificationservice.client.IdentityClient;
import com.example.notificationservice.config.RabbitConfig;
import com.example.notificationservice.dto.NotificationResponse;
import com.example.notificationservice.enums.ReferenceType;
import com.example.notificationservice.event.BookingEvent;
import com.example.notificationservice.event.PayoutEvent;
import com.example.notificationservice.event.RefundEvent;
import com.example.notificationservice.mail.BrevoMailer;
import com.example.notificationservice.model.Notification;
import com.example.notificationservice.model.NotificationRecipient;
import com.example.notificationservice.repository.NotificationRecipientRepository;
import com.example.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.web.server.ResponseStatusException;

import java.text.NumberFormat;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")
            .withZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    private final NotificationRepository notifications;
    private final NotificationRecipientRepository recipients;
    private final IdentityClient identity;
    private final BrevoMailer mailer;
    private final TransactionOperations transactions;

    @RabbitListener(queues = RabbitConfig.BOOKING_QUEUE)
    public void onBookingEvent(BookingEvent event) {
        email(save(event), event.recipientUserId());
    }

    @RabbitListener(queues = RabbitConfig.REFUND_QUEUE)
    public void onRefundEvent(RefundEvent event) {
        email(save(event), event.recipientUserId());
    }

    @RabbitListener(queues = RabbitConfig.PAYOUT_QUEUE)
    public void onPayoutEvent(PayoutEvent event) {
        email(save(event), event.recipientUserId());
    }

    // Email gửi sau khi đã lưu: Brevo hay identity lỗi thì chuông vẫn có thông báo
    private void email(Optional<Notification> created, String recipientUserId) {
        created.ifPresent(notification -> identity.contact(recipientUserId)
                .ifPresent(contact -> mailer.send(contact.email(), contact.fullName(),
                        notification.getTitle(), notification.getContent())));
    }

    // Một sự kiện (loại + đơn) chỉ tạo một thông báo dù RabbitMQ giao lại
    Optional<Notification> save(BookingEvent event) {
        String[] text = text(event);
        if (text == null) {
            log.warn("Bỏ qua sự kiện lạ: {}", event.type());
            return Optional.empty();
        }
        return store(event.type() + ":" + event.bookingId(), event.type(), text, ReferenceType.BOOKING,
                event.bookingId(), event.recipientUserId());
    }

    // Một đơn có thể có nhiều khoản hoàn nên chống trùng theo khoản hoàn
    Optional<Notification> save(RefundEvent event) {
        if (!"REFUND_COMPLETED".equals(event.type())) {
            log.warn("Bỏ qua sự kiện lạ: {}", event.type());
            return Optional.empty();
        }
        return store(event.type() + ":" + event.refundId(), "REFUND", text(event), ReferenceType.REFUND,
                event.refundId(), event.recipientUserId());
    }

    // Chống trùng theo lần chuyển tiền
    Optional<Notification> save(PayoutEvent event) {
        if (!"PAYOUT_COMPLETED".equals(event.type())) {
            log.warn("Bỏ qua sự kiện lạ: {}", event.type());
            return Optional.empty();
        }
        return store(event.type() + ":" + event.payoutId(), "PAYOUT", text(event), ReferenceType.PAYMENT,
                event.payoutId(), event.recipientUserId());
    }

    // Lưu thông báo và người nhận trong cùng một giao dịch, để không có thông báo "mồ côi"
    private Optional<Notification> store(String dedupeKey, String type, String[] text, ReferenceType referenceType,
                                         String referenceId, String recipientUserId) {
        return transactions.execute(status -> {
            if (notifications.existsByDedupeKey(dedupeKey)) {
                return Optional.<Notification>empty();
            }
            Notification notification = notifications.save(Notification.builder()
                    .dedupeKey(dedupeKey)
                    .type(type)
                    .title(text[0])
                    .content(text[1])
                    .referenceType(referenceType)
                    .referenceId(UUID.fromString(referenceId))
                    .build());
            recipients.save(NotificationRecipient.builder()
                    .notification(notification)
                    .recipientUserId(UUID.fromString(recipientUserId))
                    .build());
            return Optional.of(notification);
        });
    }

    private static String money(long amount) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(amount) + " đ";
    }

    static String[] text(PayoutEvent event) {
        return new String[]{"PawMew đã trả tiền công cho bạn",
                money(event.amount()) + " tiền công của " + event.bookingCount()
                        + " đơn đã được chuyển khoản cho bạn. Mã chuyển khoản: " + event.transferRef() + "."};
    }

    static String[] text(RefundEvent event) {
        String amount = money(event.amount());
        return new String[]{"PawMew đã hoàn tiền đơn " + event.bookingCode(),
                amount + " của đơn " + event.bookingCode() + " đã được chuyển khoản cho bạn. Mã chuyển khoản: "
                        + event.transferRef() + "."};
    }

    static String[] text(BookingEvent event) {
        String who = event.actorName() == null || event.actorName().isBlank() ? "Người dùng" : event.actorName();
        String code = event.bookingCode();
        String time = event.serviceStartAt() == null ? "" : " lúc " + TIME.format(event.serviceStartAt());
        return switch (event.type()) {
            case "BOOKING_REQUESTED" -> new String[]{"Có khách đặt lịch mới",
                    who + " muốn đặt lịch " + code + time + ". Bạn trả lời trong 24 giờ nha."};
            case "BOOKING_ACCEPTED" -> new String[]{who + " đã nhận lịch của bạn",
                    "Đơn " + code + " bắt đầu" + time + ". Số điện thoại người chăm đã hiện trong Lịch của tôi."};
            case "BOOKING_REJECTED" -> new String[]{who + " đã từ chối lịch",
                    "Đơn " + code + " không được nhận. Bạn có thể chọn người chăm khác."};
            case "BOOKING_PAID" -> new String[]{who + " đã thanh toán đơn " + code,
                    "Đơn " + code + " bắt đầu" + time + " đã được xác nhận. Bạn chuẩn bị đón bé nha."};
            case "BOOKING_CANCELLED" -> new String[]{who + " đã huỷ đơn " + code,
                    "Đơn " + code + time + " đã được huỷ."};
            case "BOOKING_CANCELLED_REFUND" -> new String[]{who + " đã huỷ đơn " + code,
                    "Đơn " + code + time + " đã được huỷ và bạn được hoàn đủ tiền. Vào Lịch của tôi để nhập tài khoản nhận tiền nha."};
            case "BOOKING_EXPIRED" -> new String[]{"Đơn " + code + " đã hết hạn",
                    "Người chăm chưa trả lời trong 24 giờ nên đơn được đóng lại. Bạn có thể đặt lại hoặc chọn người khác."};
            case "BOOKING_PAYMENT_EXPIRED" -> new String[]{"Đơn " + code + " đã hết hạn thanh toán",
                    "Đơn " + code + time + " chưa được thanh toán trước giờ bắt đầu nên đã đóng. Bạn có thể đặt lịch mới."};
            case "BOOKING_STARTED" -> new String[]{who + " đã bắt đầu chăm bé",
                    "Đơn " + code + " đang được chăm."};
            case "BOOKING_COMPLETED" -> new String[]{"Đơn " + code + " đã hoàn thành",
                    "Đơn " + code + " với " + who + " đã chăm xong. Cảm ơn bạn đã dùng PawMew."};
            case "BOOKING_ADMIN_CANCELLED" -> new String[]{"PawMew đã huỷ đơn " + code,
                    "Đơn " + code + " với " + who + time + " đã được huỷ. Bạn có thể đặt lịch mới."};
            case "BOOKING_ADMIN_REFUNDED" -> new String[]{"PawMew đã huỷ đơn " + code,
                    "Đơn " + code + " với " + who + time + " đã được huỷ và bạn được hoàn đủ tiền. "
                            + "Vào Lịch của tôi để nhập tài khoản nhận tiền nha."};
            case "BOOKING_ADMIN_CANCELLED_SITTER" -> new String[]{"PawMew đã huỷ đơn " + code,
                    "Đơn " + code + " của khách " + who + time + " đã được huỷ. Bạn không cần thực hiện đơn này."};
            case "BOOKING_ADMIN_COMPLETED_SITTER" -> new String[]{"PawMew đã đóng đơn " + code + " là hoàn thành",
                    "Đơn " + code + " của khách " + who + " được ghi nhận đã chăm xong, tiền công đã vào mục Tiền công."};
            default -> null;
        };
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> inbox(UUID userId) {
        return recipients.findTop30ByRecipientUserIdOrderByCreatedAtDesc(userId).stream()
                .map(r -> new NotificationResponse(r.getId(), r.getNotification().getType(),
                        r.getNotification().getTitle(), r.getNotification().getContent(),
                        r.getNotification().getReferenceType(), r.getNotification().getReferenceId(),
                        r.getIsRead(), r.getCreatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(UUID userId) {
        return recipients.countByRecipientUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markRead(UUID userId, UUID id) {
        NotificationRecipient recipient = recipients.findByIdAndRecipientUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy thông báo"));
        if (!recipient.getIsRead()) {
            recipient.setIsRead(true);
            recipient.setReadAt(java.time.Instant.now());
        }
    }

    @Transactional
    public void markAllRead(UUID userId) {
        recipients.markAllRead(userId);
    }
}
