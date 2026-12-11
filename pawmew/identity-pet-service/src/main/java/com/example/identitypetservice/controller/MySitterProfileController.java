package com.example.identitypetservice.controller;

import com.example.identitypetservice.dto.request.SitterProfileCreateRequest;
import com.example.identitypetservice.dto.request.SitterProfileUpdateRequest;
import com.example.identitypetservice.dto.response.SitterProfilePrivateResponse;
import com.example.identitypetservice.dto.response.auth.BecomeSitterResponse;
import com.example.identitypetservice.security.TokenService;
import com.example.identitypetservice.service.SitterProfileService;
import com.example.identitypetservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

// Người dùng đã đăng nhập tự chọn đăng ký làm sitter, và quản lý hồ sơ của chính mình
@RestController
@RequestMapping("/api/identity-pet/sitters/me")
@RequiredArgsConstructor
public class MySitterProfileController {

    private final SitterProfileService sitterProfileService;
    private final UserService userService;
    private final TokenService tokenService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BecomeSitterResponse register(@AuthenticationPrincipal Jwt jwt,
                                         @Valid @RequestBody SitterProfileCreateRequest request) {
        UUID userId = UUID.fromString(jwt.getSubject());
        SitterProfilePrivateResponse profile = sitterProfileService.create(userId, request);
        // Role vừa đổi (CUSTOMER -> PET_SITTER) nên cấp token mới
        String token = tokenService.issue(userId, userService.getById(userId).getRole());
        return new BecomeSitterResponse(token, "Bearer", profile);
    }

    @GetMapping
    public SitterProfilePrivateResponse get(@AuthenticationPrincipal Jwt jwt) {
        return sitterProfileService.getPrivateByUserId(UUID.fromString(jwt.getSubject()));
    }

    @PutMapping
    public SitterProfilePrivateResponse update(@AuthenticationPrincipal Jwt jwt,
                                               @Valid @RequestBody SitterProfileUpdateRequest request) {
        return sitterProfileService.update(UUID.fromString(jwt.getSubject()), request);
    }
}
