package com.example.identitypetservice.repository;

import com.example.identitypetservice.model.user_and_pet.AnimalCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;

@Repository
public interface AnimalCategoryRepository extends JpaRepository<AnimalCategory, UUID> {
    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, UUID id);

    List<AnimalCategory> findAllByIsActiveTrueOrderByDisplayOrderAsc();
}
