package com.example.notificationservice.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.example.notificationservice.config.HttpTimeouts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

// Hỏi email người nhận ở identity qua đường nội bộ (không đi qua gateway)
@Component
public class IdentityClient {

    private static final Logger log = LoggerFactory.getLogger(IdentityClient.class);

    private final RestClient http;
    private final String apiKey;

    public IdentityClient(@Value("${identity.url}") String url, @Value("${internal.api-key:}") String apiKey) {
        this.http = RestClient.builder().baseUrl(url)
                .requestFactory(HttpTimeouts.factory(HttpTimeouts.READ))
                .build();
        this.apiKey = apiKey;
    }

    public record Contact(String id, String email, String fullName) {
    }

    public Optional<Contact> contact(String userId) {
        if (apiKey.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(http.get().uri("/internal/users/{id}/contact", userId)
                    .header("X-Internal-Key", apiKey).retrieve().body(Contact.class));
        } catch (RuntimeException ex) {
            log.warn("Không lấy được email của người dùng {}: {}", userId, ex.getMessage());
            return Optional.empty();
        }
    }
}
