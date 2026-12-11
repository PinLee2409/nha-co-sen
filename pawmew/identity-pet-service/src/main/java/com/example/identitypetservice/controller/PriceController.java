package com.example.identitypetservice.controller;

import com.example.identitypetservice.dto.response.PriceResponse;
import com.example.identitypetservice.service.SitterServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Bảng giá công khai
@RestController
@RequestMapping("/api/identity-pet/prices")
@RequiredArgsConstructor
public class PriceController {

    private final SitterServiceService sitterServiceService;

    @GetMapping
    public List<PriceResponse> getLowestPrices() {
        return sitterServiceService.getLowestPrices();
    }
}
