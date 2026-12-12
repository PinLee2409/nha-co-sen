package com.example.paymentservice.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

// Gửi sự kiện sau khi giao dịch database đã lưu xong. RabbitMQ hỏng thì chỉ ghi log: việc xác nhận hoàn tiền vẫn thành công.
@Component
public class RefundEventPublisher {

    public static final String EXCHANGE = "pawmew.events";

    private static final Logger log = LoggerFactory.getLogger(RefundEventPublisher.class);

    private final AmqpTemplate amqp;

    public RefundEventPublisher(AmqpTemplate amqp) {
        this.amqp = amqp;
    }

    public void publish(RefundEvent event) {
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

    private void send(RefundEvent event) {
        try {
            amqp.convertAndSend(EXCHANGE, "refund.completed", event);
        } catch (RuntimeException ex) {
            log.warn("Không gửi được sự kiện hoàn tiền của đơn {}: {}", event.bookingCode(), ex.getMessage());
        }
    }
}
