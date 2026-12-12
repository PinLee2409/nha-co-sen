package com.example.notificationservice.config;

import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.time.Duration;

// Gọi service khác phải có giới hạn thời gian, để một service treo không kéo theo service gọi nó
public final class HttpTimeouts {

    private static final Duration CONNECT = Duration.ofSeconds(3);
    public static final Duration READ = Duration.ofSeconds(5);

    private HttpTimeouts() {
    }

    public static ClientHttpRequestFactory factory(Duration readTimeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT);
        factory.setReadTimeout(readTimeout);
        return factory;
    }
}
