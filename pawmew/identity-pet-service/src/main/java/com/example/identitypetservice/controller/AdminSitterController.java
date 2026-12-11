package com.example.identitypetservice.controller;

import com.example.identitypetservice.dto.request.RejectSitterRequest;
import com.example.identitypetservice.dto.response.SitterApplicationResponse;
import com.example.identitypetservice.service.SitterReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

// Chỉ ADMIN vào được (SecurityConfig)
@RestController
@RequestMapping("/api/identity-pet/admin/sitters")
@RequiredArgsConstructor
public class AdminSitterController {

    private final SitterReviewService sitterReviewService;

    @GetMapping
    public List<SitterApplicationResponse> getSubmitted() {
        return sitterReviewService.getSubmitted();
    }

    @PostMapping("/{userId}/approve")
    public SitterApplicationResponse approve(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID userId) {
        return sitterReviewService.approve(UUID.fromString(jwt.getSubject()), userId);
    }

    @PostMapping("/{userId}/reject")
    public SitterApplicationResponse reject(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID userId,
                                            @Valid @RequestBody RejectSitterRequest request) {
        return sitterReviewService.reject(UUID.fromString(jwt.getSubject()), userId, request.reason());
    }
}
