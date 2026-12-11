package com.example.identitypetservice.mapper;

import com.example.identitypetservice.dto.request.SitterServiceCreateRequest;
import com.example.identitypetservice.dto.request.SitterServiceUpdateRequest;
import com.example.identitypetservice.dto.response.SitterServiceResponse;
import com.example.identitypetservice.model.sitter_and_service.SitterService;
import org.springframework.stereotype.Component;

@Component
public class SitterServiceMapper {

    public SitterService toEntity(SitterServiceCreateRequest request) {
        SitterService entity = new SitterService();
        entity.setServiceType(request.getServiceType());
        entity.setBasePrice(request.getBasePrice());
        entity.setDurationMinutes(request.getDurationMinutes());
        entity.setMaxPetWeightKg(request.getMaxPetWeightKg());
        entity.setDescription(request.getDescription());
        entity.setIsActive(request.getIsActive());
        return entity;
    }

    public void updateEntity(SitterServiceUpdateRequest request, SitterService entity) {
        entity.setServiceType(request.getServiceType());
        entity.setBasePrice(request.getBasePrice());
        entity.setDurationMinutes(request.getDurationMinutes());
        entity.setMaxPetWeightKg(request.getMaxPetWeightKg());
        entity.setDescription(request.getDescription());
        entity.setIsActive(request.getIsActive());
    }

    public SitterServiceResponse toResponse(SitterService entity) {
        SitterServiceResponse response = new SitterServiceResponse();
        response.setId(entity.getId());
        response.setServiceType(entity.getServiceType());
        response.setBasePrice(entity.getBasePrice());
        response.setDurationMinutes(entity.getDurationMinutes());
        response.setMaxPetWeightKg(entity.getMaxPetWeightKg());
        response.setDescription(entity.getDescription());
        response.setIsActive(entity.getIsActive());
        response.setSitterId(entity.getSitter().getUserId());
        response.setAnimalCategoryId(entity.getAnimalCategory().getId());
        response.setAnimalCategoryName(entity.getAnimalCategory().getName());
        return response;
    }
}
