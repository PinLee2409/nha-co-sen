package com.example.bookingservice.controller;

import com.example.bookingservice.dto.request.CareLogRequest;
import com.example.bookingservice.dto.response.CareLogResponse;
import com.example.bookingservice.service.CareLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings/{bookingId}/care-logs")
@RequiredArgsConstructor
public class CareLogController {

    private final CareLogService service;

    @GetMapping
    public List<CareLogResponse> list(@AuthenticationPrincipal Jwt jwt, @PathVariable String bookingId) {
        return service.list(jwt.getSubject(), bookingId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CareLogResponse add(@AuthenticationPrincipal Jwt jwt, @PathVariable String bookingId,
                               @Valid @RequestBody CareLogRequest request) {
        return service.add(jwt.getSubject(), bookingId, request);
    }
}
