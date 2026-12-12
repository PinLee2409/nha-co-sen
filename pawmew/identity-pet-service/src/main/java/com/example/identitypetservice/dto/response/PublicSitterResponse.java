package com.example.identitypetservice.dto.response;

import com.example.identitypetservice.enums.ServiceType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

// Hồ sơ người chăm cho khách xem: không có địa chỉ cụ thể, email, số điện thoại, giấy tờ, tài khoản ngân hàng
public record PublicSitterResponse(
        UUID id,
        String fullName,
        String bio,
        String certifications,
        Integer experienceYears,
        String province,
        String district,
        BigDecimal rating,
        Integer ratingCount,
        List<Service> services) {

    public record Service(
            UUID id,
            ServiceType serviceType,
            UUID animalCategoryId,
            String animalCategoryName,
            Long basePrice,
            Integer durationMinutes,
            BigDecimal maxPetWeightKg,
            String description) {
    }
}
