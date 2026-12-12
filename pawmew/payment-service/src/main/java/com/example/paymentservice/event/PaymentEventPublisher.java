package com.example.paymentservice.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

// Gửi sự kiện sau khi giao dịch database đã lưu xong. RabbitMQ hỏng thì chỉ ghi log: việc xác nhận chuyển tiền vẫn thành công.
@Component
public class PaymentEventPublisher {

    public static final String EXCHANGE = "pawmew.events";

    private static final Logger log = LoggerFactory.getLogger(PaymentEventPublisher.class);

    private final AmqpTemplate amqp;

    public PaymentEventPublisher(AmqpTemplate amqp) {
        this.amqp = amqp;
    }

    public void publish(RefundEvent event) {
        afterCommit("refund.completed", event, "hoàn tiền của đơn " + event.bookingCode());
    }

    public void publish(PayoutEvent event) {
        afterCommit("payout.completed", event, "trả tiền công " + event.payoutId());
    }

    private void afterCommit(String routingKey, Object event, String what) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(routingKey, event, what);
                }
            });
        } else {
            send(routingKey, event, what);
        }
    }

    private void send(String routingKey, Object event, String what) {
        try {
            amqp.convertAndSend(EXCHANGE, routingKey, event);
        } catch (RuntimeException ex) {
            log.warn("Không gửi được sự kiện {}: {}", what, ex.getMessage());
        }
    }
}
