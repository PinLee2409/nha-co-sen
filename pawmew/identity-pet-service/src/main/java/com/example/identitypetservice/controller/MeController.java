package com.example.identitypetservice.controller;

import com.example.identitypetservice.dto.request.UserUpdateRequest;
import com.example.identitypetservice.dto.response.UserResponse;
import com.example.identitypetservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

// id luôn lấy từ token, không nhận từ client
@RestController
@RequestMapping("/api/identity-pet/me")
@RequiredArgsConstructor
public class MeController {

    private final UserService userService;

    @GetMapping
    public UserResponse get(@AuthenticationPrincipal Jwt jwt) {
        return userService.getById(UUID.fromString(jwt.getSubject()));
    }

    @PutMapping
    public UserResponse update(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UserUpdateRequest request) {
        return userService.update(UUID.fromString(jwt.getSubject()), request);
    }
}
