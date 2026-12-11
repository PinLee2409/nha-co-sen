package com.example.identitypetservice.controller;

import com.example.identitypetservice.dto.request.PetCreateRequest;
import com.example.identitypetservice.dto.request.PetUpdateRequest;
import com.example.identitypetservice.dto.response.PetResponse;
import com.example.identitypetservice.service.PetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

// Thú cưng của người đang đăng nhập; chủ luôn lấy từ token
@RestController
@RequestMapping("/api/identity-pet/me/pets")
@RequiredArgsConstructor
public class MyPetController {

    private final PetService petService;

    @GetMapping
    public List<PetResponse> getAll(@AuthenticationPrincipal Jwt jwt) {
        return petService.getAll(ownerId(jwt));
    }

    @GetMapping("/{id}")
    public PetResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return petService.getById(ownerId(jwt), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PetResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PetCreateRequest request) {
        return petService.create(ownerId(jwt), request);
    }

    @PutMapping("/{id}")
    public PetResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                              @Valid @RequestBody PetUpdateRequest request) {
        return petService.update(ownerId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        petService.delete(ownerId(jwt), id);
    }

    private static UUID ownerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
