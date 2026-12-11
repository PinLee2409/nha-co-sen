package com.example.identitypetservice.repository;

import com.example.identitypetservice.model.user_and_pet.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Repository
public interface PetRepository extends JpaRepository<Pet, UUID> {
    List<Pet> findAllByOwner_Id(UUID ownerId);

    Optional<Pet> findByIdAndOwner_Id(UUID id, UUID ownerId);
}
