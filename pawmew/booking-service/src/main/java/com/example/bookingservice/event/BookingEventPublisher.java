package com.example.bookingservice.event;

import com.example.bookingservice.model.Booking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

// Gửi sự kiện sau khi giao dịch database đã lưu xong. RabbitMQ hỏng thì chỉ ghi log: đặt lịch vẫn thành công.
@Component
public class BookingEventPublisher {

    public static final String EXCHANGE = "pawmew.events";

    private static final Logger log = LoggerFactory.getLogger(BookingEventPublisher.class);

    private final AmqpTemplate amqp;

    public BookingEventPublisher(AmqpTemplate amqp) {
        this.amqp = amqp;
    }

    public void publish(String type, Booking booking, String recipientUserId, String actorName) {
        BookingEvent event = new BookingEvent(type, booking.getId(), booking.getBookingCode(),
                recipientUserId, actorName, booking.getServiceStartAt());
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(event);
                }
            });
        } else {
            send(event);
        }
    }

    private void send(BookingEvent event) {
        try {
            amqp.convertAndSend(EXCHANGE, "booking." + event.type().toLowerCase(), event);
        } catch (RuntimeException ex) {
            log.warn("Không gửi được sự kiện {} của đơn {}: {}", event.type(), event.bookingCode(), ex.getMessage());
        }
    }
}
