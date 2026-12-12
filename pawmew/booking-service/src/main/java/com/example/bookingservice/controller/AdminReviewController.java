package com.example.bookingservice.controller;

import com.example.bookingservice.dto.response.AdminReview;
import com.example.bookingservice.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Chỉ ADMIN vào được (SecurityConfig)
@RestController
@RequestMapping("/api/reviews/admin")
@RequiredArgsConstructor
public class AdminReviewController {

    private final ReviewService service;

    @GetMapping
    public List<AdminReview> list(@RequestParam(defaultValue = "false") boolean hidden) {
        return service.forAdmin(hidden);
    }

    @PostMapping("/{id}/hide")
    public AdminReview hide(@AuthenticationPrincipal Jwt jwt, @PathVariable String id,
                            @RequestBody Map<String, String> body) {
        return service.hide(jwt.getSubject(), id, body.get("reason"));
    }

    @PostMapping("/{id}/unhide")
    public AdminReview unhide(@PathVariable String id) {
        return service.unhide(id);
    }
}
