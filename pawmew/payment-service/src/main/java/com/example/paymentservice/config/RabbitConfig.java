package com.example.paymentservice.config;

import com.example.paymentservice.event.RefundEventPublisher;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // Khai báo exchange ở cả hai phía để bên nào chạy trước cũng được
    @Bean
    TopicExchange eventsExchange() {
        return new TopicExchange(RefundEventPublisher.EXCHANGE, true, false);
    }

    @Bean
    MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
