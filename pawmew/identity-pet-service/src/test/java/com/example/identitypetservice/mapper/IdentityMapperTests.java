package com.example.identitypetservice.mapper;

import com.example.identitypetservice.dto.request.SitterProfileUpdateRequest;
import com.example.identitypetservice.dto.request.SitterServiceUpdateRequest;
import com.example.identitypetservice.dto.request.UserCreateRequest;
import com.example.identitypetservice.dto.request.UserUpdateRequest;
import com.example.identitypetservice.enums.KycStatus;
import com.example.identitypetservice.enums.ServiceType;
import com.example.identitypetservice.model.sitter_and_service.SitterProfile;
import com.example.identitypetservice.model.sitter_and_service.SitterService;
import com.example.identitypetservice.model.user_and_pet.AnimalCategory;
import com.example.identitypetservice.model.user_and_pet.Pet;
import com.example.identitypetservice.model.user_and_pet.User;
import com.example.identitypetservice.model.user_and_pet.enums.UserRole;
import com.example.identitypetservice.model.user_and_pet.enums.UserStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class IdentityMapperTests {

    @Test
    void userMappingNeverStoresRawPasswordOrChangesAccountPrivilegesDuringProfileUpdate() {
        UserMapper mapper = new UserMapper();
        UserCreateRequest create = new UserCreateRequest();
        create.setEmail("an@example.com");
        create.setPassword("example-password");
        create.setFullName("An");
        User user = mapper.toEntity(create);
        assertNull(user.getId());
        assertNull(user.getPasswordHash());
        assertEquals(UserRole.CUSTOMER, user.getRole());
        assertEquals(UserStatus.ACTIVE, user.getStatus());

        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-01-01T00:00:00Z");
        user.setId(id);
        user.setPasswordHash("already-hashed-password");
        user.setRole(UserRole.ADMIN);
        user.setStatus(UserStatus.BANNED);
        user.setCreatedAt(createdAt);
        user.setPhone("0123456789");
        UserUpdateRequest update = new UserUpdateRequest();
        update.setFullName("New name");
        mapper.updateEntity(update, user);

        assertEquals(id, user.getId());
        assertEquals("already-hashed-password", user.getPasswordHash());
        assertEquals("an@example.com", user.getEmail());
        assertEquals(UserRole.ADMIN, user.getRole());
        assertEquals(UserStatus.BANNED, user.getStatus());
        assertEquals(createdAt, user.getCreatedAt());
        assertEquals("New name", user.getFullName());
        assertNull(user.getPhone()); // Full update clears omitted optional fields.
    }

    @Test
    void sitterProfileUpdatePreservesReviewDecisionAndRatings() {
        SitterProfileMapper mapper = new SitterProfileMapper();
        User owner = new User();
        owner.setId(UUID.randomUUID());
        User reviewer = new User();
        reviewer.setId(UUID.randomUUID());
        SitterProfile profile = new SitterProfile();
        profile.setUser(owner);
        profile.setUserId(owner.getId());
        profile.setKycStatus(KycStatus.VERIFIED);
        profile.setKycReviewedBy(reviewer);
        profile.setRatingSum(9L);
        profile.setRatingCount(2);
        profile.setRating(new BigDecimal("4.50"));

        SitterProfileUpdateRequest update = new SitterProfileUpdateRequest();
        update.setBio("New introduction");
        update.setExperienceYears(3);
        update.setIsAcceptingBookings(false);
        update.setBankNo("test-account");
        update.setKycDocumentUrls(List.of("https://example.com/document.jpg"));
        mapper.updateEntity(update, profile);

        assertSame(owner, profile.getUser());
        assertEquals(owner.getId(), profile.getUserId());
        assertEquals(KycStatus.VERIFIED, profile.getKycStatus());
        assertSame(reviewer, profile.getKycReviewedBy());
        assertEquals(9L, profile.getRatingSum());
        assertEquals(2, profile.getRatingCount());
        assertEquals(new BigDecimal("4.50"), profile.getRating());
        assertEquals("New introduction", mapper.toResponse(profile).getBio());
        var privateResponse = mapper.toPrivateResponse(profile);
        assertEquals("test-account", privateResponse.getBankNo());
        assertEquals(reviewer.getId(), privateResponse.getKycReviewedById());
        assertEquals(update.getKycDocumentUrls(), privateResponse.getKycDocumentUrls());
    }

    @Test
    void flattensEntityRelationsAndPreservesServiceOwnershipDuringUpdate() {
        User owner = new User();
        owner.setId(UUID.randomUUID());
        AnimalCategory category = new AnimalCategory();
        category.setId(UUID.randomUUID());
        category.setName("Cat");
        Pet pet = new Pet();
        pet.setOwner(owner);
        pet.setAnimalCategory(category);
        var petResponse = new PetMapper().toResponse(pet);
        assertEquals(owner.getId(), petResponse.getOwnerId());
        assertEquals(category.getId(), petResponse.getAnimalCategoryId());
        assertEquals("Cat", petResponse.getAnimalCategoryName());

        SitterProfile sitter = new SitterProfile();
        sitter.setUserId(owner.getId());
        SitterService service = new SitterService();
        service.setId(UUID.randomUUID());
        UUID id = service.getId();
        service.setSitter(sitter);
        service.setAnimalCategory(category);
        SitterServiceUpdateRequest update = new SitterServiceUpdateRequest();
        update.setServiceType(ServiceType.WALKING);
        update.setBasePrice(80000L);
        update.setDurationMinutes(30);
        update.setIsActive(true);
        SitterServiceMapper mapper = new SitterServiceMapper();
        mapper.updateEntity(update, service);

        assertEquals(id, service.getId());
        assertSame(sitter, service.getSitter());
        assertSame(category, service.getAnimalCategory());
        var response = mapper.toResponse(service);
        assertEquals(owner.getId(), response.getSitterId());
        assertEquals(category.getId(), response.getAnimalCategoryId());
        assertEquals("Cat", response.getAnimalCategoryName());
    }
}
