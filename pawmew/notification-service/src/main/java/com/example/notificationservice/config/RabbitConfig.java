package com.example.notificationservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "pawmew.events";
    public static final String BOOKING_QUEUE = "notification.booking";
    public static final String REFUND_QUEUE = "notification.refund";
    public static final String PAYOUT_QUEUE = "notification.payout";

    @Bean
    TopicExchange eventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    Queue bookingQueue() {
        return new Queue(BOOKING_QUEUE, true);
    }

    @Bean
    Binding bookingBinding(Queue bookingQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(bookingQueue).to(eventsExchange).with("booking.#");
    }

    @Bean
    Queue refundQueue() {
        return new Queue(REFUND_QUEUE, true);
    }

    @Bean
    Binding refundBinding(Queue refundQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(refundQueue).to(eventsExchange).with("refund.#");
    }

    @Bean
    Queue payoutQueue() {
        return new Queue(PAYOUT_QUEUE, true);
    }

    @Bean
    Binding payoutBinding(Queue payoutQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(payoutQueue).to(eventsExchange).with("payout.#");
    }

    // Tin nhắn dạng JSON; kiểu dữ liệu lấy theo tham số của listener nên không phụ thuộc tên class bên gửi
    @Bean
    MessageConverter messageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setTypePrecedence(org.springframework.amqp.support.converter.JacksonJavaTypeMapper.TypePrecedence.INFERRED);
        return converter;
    }
}
