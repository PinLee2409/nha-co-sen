package com.example.bookingservice.controller;

import com.example.bookingservice.dto.request.ReviewReplyRequest;
import com.example.bookingservice.dto.request.ReviewRequest;
import com.example.bookingservice.dto.response.ReviewResponse;
import com.example.bookingservice.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService service;

    @GetMapping("/mine")
    public List<ReviewResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return service.mine(jwt.getSubject());
    }

    // Công khai: khách xem trước khi đặt lịch
    @GetMapping("/sitters/{sitterId}")
    public List<ReviewResponse> ofSitter(@PathVariable String sitterId) {
        return service.ofSitter(sitterId);
    }

    @PostMapping("/bookings/{bookingId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@AuthenticationPrincipal Jwt jwt, @PathVariable String bookingId,
                                 @Valid @RequestBody ReviewRequest request) {
        return service.create(jwt.getSubject(), bookingId, request);
    }

    @PostMapping("/bookings/{bookingId}/reply")
    public ReviewResponse reply(@AuthenticationPrincipal Jwt jwt, @PathVariable String bookingId,
                                @Valid @RequestBody ReviewReplyRequest request) {
        return service.reply(jwt.getSubject(), bookingId, request.reply());
    }
}
