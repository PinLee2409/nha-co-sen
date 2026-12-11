package com.example.identitypetservice.dto.response;

import com.example.identitypetservice.enums.ServiceType;

import java.util.UUID;

// Giá thấp nhất của một dịch vụ cho một loài, tính trên các người chăm đã duyệt
public record PriceResponse(ServiceType serviceType, UUID animalCategoryId, Long minPrice, Long sitterCount) {
}
