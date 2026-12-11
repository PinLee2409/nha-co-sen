package com.example.identitypetservice.controller;

import com.example.identitypetservice.dto.response.AnimalCategoryResponse;
import com.example.identitypetservice.service.AnimalCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Danh sách loài đang nhận, ai cũng xem được
@RestController
@RequestMapping("/api/identity-pet/animal-categories")
@RequiredArgsConstructor
public class AnimalCategoryController {

    private final AnimalCategoryService animalCategoryService;

    @GetMapping
    public List<AnimalCategoryResponse> getActive() {
        return animalCategoryService.getActive();
    }
}
