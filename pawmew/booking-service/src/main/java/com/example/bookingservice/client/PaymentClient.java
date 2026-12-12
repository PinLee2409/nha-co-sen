package com.example.bookingservice.client;

import com.example.bookingservice.config.HttpTimeouts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

// Báo payment-service chốt tiền khi đơn đã thanh toán bị huỷ hoặc đã chăm xong (đường nội bộ, không đi qua gateway)
@Component
public class PaymentClient {

    private final RestClient http;
    private final String apiKey;

    public PaymentClient(@Value("${payment.url}") String url, @Value("${internal.api-key:}") String apiKey) {
        // Chờ lâu hơn các lần gọi khác: trong lúc chốt tiền, payment còn hỏi ngược lại booking
        this.http = RestClient.builder().baseUrl(url)
                .requestFactory(HttpTimeouts.factory(Duration.ofSeconds(10)))
                .build();
        this.apiKey = apiKey;
    }

    /** Đơn chăm xong: ghi tiền công người chăm. Lỗi thì ném 503 để đơn chưa bị đóng. */
    public void settleCompletion(String bookingId) {
        try {
            http.post().uri("/internal/payments/bookings/{id}/complete", bookingId)
                    .header("X-Internal-Key", apiKey)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Chưa ghi nhận được tiền công nên đơn chưa đóng, bạn thử lại sau nha");
        }
    }

    /** cancelledBy: CUSTOMER, SITTER hoặc ADMIN. Lỗi thì ném 503 để việc huỷ đơn được hoàn tác, không để lệch tiền. */
    public void settleCancellation(String bookingId, String cancelledBy, String refundBankInfo) {
        Map<String, String> body = new HashMap<>();
        body.put("cancelledBy", cancelledBy);
        if (refundBankInfo != null) {
            body.put("refundBankInfo", refundBankInfo);
        }
        try {
            http.post().uri("/internal/payments/bookings/{id}/cancel", bookingId)
                    .header("X-Internal-Key", apiKey)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Chưa hoàn tiền được lúc này nên chưa huỷ đơn, bạn thử lại sau nha");
        }
    }
}
