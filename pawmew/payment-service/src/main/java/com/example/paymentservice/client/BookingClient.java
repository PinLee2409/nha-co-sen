package com.example.paymentservice.client;

import com.example.paymentservice.config.HttpTimeouts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Optional;

// Hỏi booking-service qua đường nội bộ (không đi qua gateway)
@Component
public class BookingClient {

    private final RestClient http;
    private final String apiKey;

    public BookingClient(@Value("${booking.url}") String url, @Value("${internal.api-key:}") String apiKey) {
        this.http = RestClient.builder().baseUrl(url)
                .requestFactory(HttpTimeouts.factory(HttpTimeouts.READ))
                .build();
        this.apiKey = apiKey;
    }

    public record Booking(String id, String bookingCode, String customerId, String sitterId, String status,
                          Long totalAmount, Instant paymentExpiresAt, Instant serviceStartAt, Instant freeCancelUntil) {
    }

    /** Kết quả báo đã thanh toán: đơn xác nhận được, đơn không còn chờ thanh toán, hoặc chưa liên lạc được. */
    public enum PaidResult {
        CONFIRMED, REJECTED, UNREACHABLE
    }

    public Optional<Booking> find(String bookingId) {
        try {
            return Optional.ofNullable(http.get().uri("/internal/bookings/{id}", bookingId)
                    .header("X-Internal-Key", apiKey)
                    .retrieve()
                    .body(Booking.class));
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        } catch (RuntimeException ex) {
            throw new BookingUnavailableException(ex);
        }
    }

    public PaidResult markPaid(String bookingId) {
        try {
            http.post().uri("/internal/bookings/{id}/paid", bookingId)
                    .header("X-Internal-Key", apiKey)
                    .retrieve()
                    .toBodilessEntity();
            return PaidResult.CONFIRMED;
        } catch (HttpClientErrorException ex) {
            return PaidResult.REJECTED;
        } catch (RuntimeException ex) {
            return PaidResult.UNREACHABLE;
        }
    }

    public static class BookingUnavailableException extends RuntimeException {
        public BookingUnavailableException(Throwable cause) {
            super("Chưa liên lạc được booking-service", cause);
        }
    }
}
