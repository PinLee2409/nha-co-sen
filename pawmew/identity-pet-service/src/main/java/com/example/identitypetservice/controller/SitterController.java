package com.example.identitypetservice.controller;

import com.example.identitypetservice.dto.response.PublicSitterResponse;
import com.example.identitypetservice.service.SitterDirectoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

// Trang tìm người chăm, không cần đăng nhập
@RestController
@RequestMapping("/api/identity-pet/sitters")
@RequiredArgsConstructor
public class SitterController {

    private final SitterDirectoryService sitterDirectoryService;

    @GetMapping
    public List<PublicSitterResponse> getAll() {
        return sitterDirectoryService.getAll();
    }

    @GetMapping("/{id}")
    public PublicSitterResponse getById(@PathVariable UUID id) {
        return sitterDirectoryService.getById(id);
    }
}
