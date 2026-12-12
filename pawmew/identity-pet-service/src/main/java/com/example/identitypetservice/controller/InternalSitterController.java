package com.example.identitypetservice.controller;

import com.example.identitypetservice.service.SitterProfileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

// Chỉ booking-service gọi (nơi giữ các đánh giá), gateway không mở đường này ra ngoài.
// Chưa cấu hình khoá thì đóng hẳn.
@RestController
@RequestMapping("/internal/sitters")
public class InternalSitterController {

    private final SitterProfileService service;
    private final String apiKey;

    public InternalSitterController(SitterProfileService service, @Value("${internal.api-key:}") String apiKey) {
        this.service = service;
        this.apiKey = apiKey;
    }

    public record RatingTotal(long ratingSum, int ratingCount) {
    }

    @PutMapping("/{id}/rating")
    public void updateRating(@PathVariable UUID id, @RequestBody RatingTotal total,
                             @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        if (apiKey.isBlank() || key == null || !MessageDigest.isEqual(
                apiKey.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        service.updateRating(id, total.ratingSum(), total.ratingCount());
    }
}
