package com.example.identitypetservice.service;

import com.example.identitypetservice.dto.response.PublicSitterResponse;
import com.example.identitypetservice.model.sitter_and_service.SitterProfile;
import com.example.identitypetservice.model.sitter_and_service.SitterService;
import com.example.identitypetservice.repository.SitterServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

// Khách tìm người chăm: chỉ thấy người đã duyệt, đang nhận lịch và có ít nhất một dịch vụ đang mở
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SitterDirectoryService {

    private final SitterServiceRepository sitterServiceRepository;

    public List<PublicSitterResponse> getAll() {
        return toSitters(sitterServiceRepository.findOpenServices());
    }

    public PublicSitterResponse getById(UUID sitterId) {
        return toSitters(sitterServiceRepository.findOpenServicesOf(sitterId)).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy người chăm này"));
    }

    private static List<PublicSitterResponse> toSitters(List<SitterService> services) {
        return services.stream()
                .collect(Collectors.groupingBy(SitterService::getSitter, LinkedHashMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(entry -> toResponse(entry.getKey(), entry.getValue()))
                // Nhiều kinh nghiệm đứng trước
                .sorted(Comparator.comparing(PublicSitterResponse::experienceYears).reversed()
                        .thenComparing(PublicSitterResponse::fullName))
                .toList();
    }

    private static PublicSitterResponse toResponse(SitterProfile profile, List<SitterService> services) {
        return new PublicSitterResponse(profile.getUserId(), profile.getUser().getFullName(),
                profile.getBio(), profile.getCertifications(),
                profile.getExperienceYears(), profile.getProvince(), profile.getDistrict(),
                profile.getRating(), profile.getRatingCount(),
                services.stream()
                        .sorted(Comparator.comparing(SitterService::getServiceType)
                                .thenComparing(service -> service.getAnimalCategory().getName()))
                        .map(service -> new PublicSitterResponse.Service(service.getId(), service.getServiceType(),
                                service.getAnimalCategory().getId(), service.getAnimalCategory().getName(),
                                service.getBasePrice(), service.getDurationMinutes(), service.getMaxPetWeightKg(),
                                service.getDescription()))
                        .toList());
    }
}
