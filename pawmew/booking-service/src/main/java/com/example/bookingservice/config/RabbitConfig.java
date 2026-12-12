package com.example.bookingservice.config;

import com.example.bookingservice.event.BookingEventPublisher;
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
        return new TopicExchange(BookingEventPublisher.EXCHANGE, true, false);
    }

    @Bean
    MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
