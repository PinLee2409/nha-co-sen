package com.example.identitypetservice.repository;

import com.example.identitypetservice.model.sitter_and_service.SitterProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SitterProfileRepository extends JpaRepository<SitterProfile, UUID> {
}
