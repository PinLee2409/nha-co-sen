package com.example.identitypetservice.controller;

import com.example.identitypetservice.dto.request.SitterServiceCreateRequest;
import com.example.identitypetservice.dto.request.SitterServiceUpdateRequest;
import com.example.identitypetservice.dto.response.SitterServiceResponse;
import com.example.identitypetservice.service.SitterServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

// Dịch vụ và giá của người chăm đang đăng nhập (chỉ PET_SITTER, xem SecurityConfig)
@RestController
@RequestMapping("/api/identity-pet/sitters/me/services")
@RequiredArgsConstructor
public class MySitterServiceController {

    private final SitterServiceService sitterServiceService;

    @GetMapping
    public List<SitterServiceResponse> getAll(@AuthenticationPrincipal Jwt jwt) {
        return sitterServiceService.getAll(sitterId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SitterServiceResponse create(@AuthenticationPrincipal Jwt jwt,
                                        @Valid @RequestBody SitterServiceCreateRequest request) {
        return sitterServiceService.create(sitterId(jwt), request);
    }

    @PutMapping("/{id}")
    public SitterServiceResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                        @Valid @RequestBody SitterServiceUpdateRequest request) {
        return sitterServiceService.update(sitterId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        sitterServiceService.delete(sitterId(jwt), id);
    }

    private static UUID sitterId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
