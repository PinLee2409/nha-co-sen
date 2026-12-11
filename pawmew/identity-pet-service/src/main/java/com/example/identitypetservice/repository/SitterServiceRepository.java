package com.example.identitypetservice.repository;

import com.example.identitypetservice.model.sitter_and_service.SitterService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;
import com.example.identitypetservice.enums.ServiceType;

@Repository
public interface SitterServiceRepository extends JpaRepository<SitterService, UUID> {
    List<SitterService> findAllBySitter_UserId(UUID sitterId);

    Optional<SitterService> findByIdAndSitter_UserId(UUID id, UUID sitterId);

    boolean existsBySitter_UserIdAndAnimalCategory_IdAndServiceType(
            UUID sitterId, UUID animalCategoryId, ServiceType serviceType);

    boolean existsBySitter_UserIdAndAnimalCategory_IdAndServiceTypeAndIdNot(
            UUID sitterId, UUID animalCategoryId, ServiceType serviceType, UUID id);
}
