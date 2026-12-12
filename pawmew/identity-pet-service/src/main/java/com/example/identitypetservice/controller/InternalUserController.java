package com.example.identitypetservice.controller;

import com.example.identitypetservice.dto.response.UserResponse;
import com.example.identitypetservice.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

// Chỉ các service trong hệ thống gọi, gateway không mở đường này ra ngoài.
// Chưa cấu hình khoá thì đóng hẳn.
@RestController
@RequestMapping("/internal/users")
public class InternalUserController {

    private final UserService userService;
    private final String apiKey;

    public InternalUserController(UserService userService, @Value("${internal.api-key:}") String apiKey) {
        this.userService = userService;
        this.apiKey = apiKey;
    }

    public record Contact(String id, String email, String fullName) {
    }

    @GetMapping("/{id}/contact")
    public Contact contact(@PathVariable UUID id,
                           @RequestHeader(value = "X-Internal-Key", required = false) String key) {
        if (apiKey.isBlank() || key == null || !MessageDigest.isEqual(
                apiKey.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        UserResponse user = userService.getById(id);
        return new Contact(user.getId().toString(), user.getEmail(), user.getFullName());
    }
}
