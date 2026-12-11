package com.example.identitypetservice.service;

import org.springframework.http.HttpStatus;
import com.example.identitypetservice.dto.response.PublicSitterResponse;
import com.example.identitypetservice.config.JwtConfig;
import com.example.identitypetservice.config.PasswordConfig;
import com.example.identitypetservice.dto.request.*;
import com.example.identitypetservice.dto.request.auth.LoginRequest;
import com.example.identitypetservice.enums.KycStatus;
import com.example.identitypetservice.enums.ServiceType;
import com.example.identitypetservice.mapper.*;
import com.example.identitypetservice.model.user_and_pet.User;
import com.example.identitypetservice.model.user_and_pet.enums.UserRole;
import com.example.identitypetservice.model.user_and_pet.enums.VaccinationStatus;
import com.example.identitypetservice.repository.*;
import com.example.identitypetservice.security.TokenService;
import jakarta.persistence.EntityManagerFactory;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;
import org.springframework.web.server.ResponseStatusException;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(IdentityCrudTests.TestConfig.class)
class IdentityCrudTests {

    @Autowired UserService users;
    @Autowired AnimalCategoryService categories;
    @Autowired PetService pets;
    @Autowired SitterProfileService profiles;
    @Autowired SitterServiceService services;
    @Autowired SitterReviewService reviews;
    @Autowired SitterDirectoryService directory;
    @Autowired AuthService auth;
    @Autowired UserRepository userRepository;
    @Autowired SitterProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    @Autowired DataSource dataSource;

    @Test
    void userCrudHashesPasswordsChecksDuplicatesAndSoftDeletes() {
        UserCreateRequest request = userRequest();
        request.setPhone("090" + System.nanoTime());
        var created = users.create(request);
        User stored = userRepository.findById(created.getId()).orElseThrow();
        assertNotEquals(request.getPassword(), stored.getPasswordHash());
        assertTrue(passwordEncoder.matches(request.getPassword(), stored.getPasswordHash()));
        assertNotNull(created.getCreatedAt());
        request.setEmail(request.getEmail().toUpperCase());
        assertStatus(409, () -> users.create(request));

        UserCreateRequest second = userRequest();
        second.setPhone(request.getPhone());
        assertStatus(409, () -> users.create(second));
        UserUpdateRequest update = new UserUpdateRequest();
        update.setFullName("Updated name");
        update.setPhone(request.getPhone());
        assertEquals("Updated name", users.update(created.getId(), update).getFullName());
        assertEquals(stored.getEmail(), users.getById(created.getId()).getEmail());

        users.delete(created.getId());
        assertStatus(404, () -> users.getById(created.getId()));
        assertEquals(1L, jdbc().queryForObject(
                "select count(*) from users where id = ? and deleted_at is not null", Long.class, created.getId()));
        assertNotEquals(created.getId(), users.create(request).getId());
    }

    @Test
    void categoryCrudChecksSlugOrdersActiveResultsAndDeactivates() {
        AnimalCategoryCreateRequest first = categoryRequest(20);
        var firstResponse = categories.create(first);
        assertStatus(409, () -> categories.create(first));
        var second = categories.create(categoryRequest(10));
        var orderedIds = categories.getActive().stream().map(value -> value.getId()).toList();
        assertTrue(orderedIds.indexOf(second.getId()) < orderedIds.indexOf(firstResponse.getId()));

        AnimalCategoryUpdateRequest update = new AnimalCategoryUpdateRequest();
        update.setName("Updated category");
        update.setSlug(first.getSlug());
        update.setDisplayOrder(5);
        update.setIsActive(true);
        assertEquals("Updated category", categories.update(firstResponse.getId(), update).getName());
        update.setSlug(categories.getById(second.getId()).getSlug());
        assertStatus(409, () -> categories.update(firstResponse.getId(), update));

        categories.delete(firstResponse.getId());
        assertFalse(categories.getById(firstResponse.getId()).getIsActive());
        assertTrue(categories.getActive().stream().noneMatch(value -> value.getId().equals(firstResponse.getId())));
        assertTrue(categories.getAll().stream().anyMatch(value -> value.getId().equals(firstResponse.getId())));
        assertStatus(404, () -> categories.getById(UUID.randomUUID()));
    }

    @Test
    void petCrudChecksOwnershipAndKeepsExistingPetsWhenCategoryIsDisabled() {
        UUID owner = users.create(userRequest()).getId();
        UUID otherOwner = users.create(userRequest()).getId();
        UUID categoryId = categories.create(categoryRequest(0)).getId();
        PetCreateRequest request = new PetCreateRequest();
        request.setName("Miu");
        request.setAnimalCategoryId(categoryId);
        var pet = pets.create(owner, request);
        pets.create(owner, request);
        assertEquals(2, pets.getAll(owner).size());
        assertEquals(owner, pet.getOwnerId());
        assertStatus(404, () -> pets.getById(otherOwner, pet.getId()));
        assertStatus(404, () -> pets.delete(otherOwner, pet.getId()));

        categories.delete(categoryId);
        assertStatus(400, () -> pets.create(owner, request));
        PetUpdateRequest update = new PetUpdateRequest();
        update.setName("Updated Miu");
        update.setAnimalCategoryId(categoryId);
        update.setVaccinationStatus(VaccinationStatus.UP_TO_DATE);
        assertStatus(404, () -> pets.update(otherOwner, pet.getId(), update));
        assertEquals("Updated Miu", pets.update(owner, pet.getId(), update).getName());

        pets.delete(owner, pet.getId());
        assertStatus(404, () -> pets.getById(owner, pet.getId()));
        assertEquals(1, pets.getAll(owner).size());
        assertEquals(1L, jdbc().queryForObject(
                "select count(*) from pets where id = ? and deleted_at is not null", Long.class, pet.getId()));
    }

    @Test
    void profileCrudSharesUserIdAndResetsKycWhenDocumentsChange() {
        UUID userId = users.create(userRequest()).getId();
        SitterProfileCreateRequest request = new SitterProfileCreateRequest();
        var profile = profiles.create(userId, request);
        assertEquals(userId, profile.getUserId());
        assertEquals(UserRole.PET_SITTER, users.getById(userId).getRole());
        assertStatus(409, () -> profiles.create(userId, request));
        assertEquals(KycStatus.PENDING, profile.getKycStatus());

        var stored = profileRepository.findById(userId).orElseThrow();
        stored.setKycStatus(KycStatus.VERIFIED);
        profileRepository.saveAndFlush(stored);
        SitterProfileUpdateRequest update = new SitterProfileUpdateRequest();
        update.setBio("Updated profile");
        update.setExperienceYears(2);
        update.setIsAcceptingBookings(true);
        update.setKycDocumentUrls(List.of("https://example.com/new-document.jpg"));
        update.setBankNo("test-account");
        assertEquals(KycStatus.PENDING, profiles.update(userId, update).getKycStatus());
        assertEquals("test-account", profiles.getPrivateByUserId(userId).getBankNo());
        assertEquals("Updated profile", profiles.getById(userId).getBio());
        profiles.delete(userId);
        assertFalse(profiles.getById(userId).getIsAcceptingBookings());
        assertTrue(profileRepository.existsById(userId));
    }

    @Test
    void onlyAdminsReviewSittersAndRejectedProfilesCanBeSentAgain() {
        UUID sitterId = users.create(userRequest()).getId();
        profiles.create(sitterId, new SitterProfileCreateRequest());
        UUID adminId = users.create(userRequest()).getId();
        assertStatus(403, () -> reviews.approve(adminId, sitterId));
        User admin = userRepository.findById(adminId).orElseThrow();
        admin.setRole(UserRole.ADMIN);
        userRepository.saveAndFlush(admin);

        assertTrue(reviews.getSubmitted().stream().anyMatch(item -> item.userId().equals(sitterId)));
        assertEquals(KycStatus.VERIFIED, reviews.approve(adminId, sitterId).kycStatus());
        assertStatus(409, () -> reviews.approve(adminId, sitterId));
        assertEquals(KycStatus.REJECTED, reviews.reject(adminId, sitterId, " Thiếu thông tin ").kycStatus());
        assertStatus(409, () -> reviews.reject(adminId, sitterId, "Lần nữa"));
        assertEquals("Thiếu thông tin", profiles.getPrivateByUserId(sitterId).getKycRejectionReason());

        SitterProfileUpdateRequest update = new SitterProfileUpdateRequest();
        update.setExperienceYears(1);
        update.setIsAcceptingBookings(true);
        var resent = profiles.update(sitterId, update);
        assertEquals(KycStatus.PENDING, resent.getKycStatus());
        assertNull(resent.getKycRejectionReason());
    }

    @Test
    void adminsAndUsersSignInThroughSeparateDoors() {
        UserCreateRequest request = userRequest();
        UUID userId = users.create(request).getId();
        LoginRequest login = new LoginRequest(request.getEmail(), request.getPassword());
        assertNotNull(auth.login(login).accessToken());
        assertStatus(401, () -> auth.adminLogin(login));

        User user = userRepository.findById(userId).orElseThrow();
        user.setRole(UserRole.ADMIN);
        userRepository.saveAndFlush(user);
        assertNotNull(auth.adminLogin(login).accessToken());
        assertStatus(401, () -> auth.login(login));
    }

    @Test
    void offeringCrudChecksDuplicatesOwnershipAndDurationAndAllowsReplacementAfterSoftDelete() {
        UUID sitterId = users.create(userRequest()).getId();
        profiles.create(sitterId, new SitterProfileCreateRequest());
        UUID categoryId = categories.create(categoryRequest(0)).getId();
        SitterServiceCreateRequest request = new SitterServiceCreateRequest();
        request.setAnimalCategoryId(categoryId);
        request.setServiceType(ServiceType.BOARDING);
        request.setBasePrice(150000L);
        var boarding = services.create(sitterId, request);
        assertEquals(sitterId, boarding.getSitterId());
        assertStatus(409, () -> services.create(sitterId, request));
        assertStatus(404, () -> services.delete(UUID.randomUUID(), boarding.getId()));

        request.setServiceType(ServiceType.WALKING);
        assertThrows(ConstraintViolationException.class, () -> services.create(sitterId, request));
        request.setDurationMinutes(30);
        var walking = services.create(sitterId, request);
        assertEquals(2, services.getAll(sitterId).size());
        SitterServiceUpdateRequest update = new SitterServiceUpdateRequest();
        update.setAnimalCategoryId(categoryId);
        update.setServiceType(ServiceType.WALKING);
        update.setBasePrice(90000L);
        update.setDurationMinutes(45);
        update.setIsActive(true);
        assertEquals(45, services.update(sitterId, walking.getId(), update).getDurationMinutes());
        update.setServiceType(ServiceType.BOARDING);
        update.setDurationMinutes(null);
        assertStatus(409, () -> services.update(sitterId, walking.getId(), update));

        services.delete(sitterId, boarding.getId());
        assertStatus(404, () -> services.getById(boarding.getId()));
        request.setServiceType(ServiceType.BOARDING);
        request.setDurationMinutes(null);
        assertNotEquals(boarding.getId(), services.create(sitterId, request).getId());
    }

    @Test
    void priceListOnlyCountsOpenServicesOfVerifiedSitters() {
        UUID categoryId = categories.create(categoryRequest(0)).getId();
        UUID verified = sitterWithService(categoryId, 200000L, true, KycStatus.VERIFIED);
        sitterWithService(categoryId, 250000L, true, KycStatus.VERIFIED);
        sitterWithService(categoryId, 10000L, false, KycStatus.VERIFIED);
        sitterWithService(categoryId, 20000L, true, KycStatus.PENDING);

        var rows = services.getLowestPrices().stream()
                .filter(row -> row.animalCategoryId().equals(categoryId)).toList();
        assertEquals(1, rows.size());
        assertEquals(200000L, rows.get(0).minPrice());
        assertEquals(2L, rows.get(0).sitterCount());

        profiles.delete(verified);
        assertEquals(250000L, services.getLowestPrices().stream()
                .filter(row -> row.animalCategoryId().equals(categoryId)).findFirst().orElseThrow().minPrice());
    }

    @Test
    void customersOnlySeeVerifiedSittersWithOpenServices() {
        UUID categoryId = categories.create(categoryRequest(0)).getId();
        UUID verified = sitterWithService(categoryId, 200000L, true, KycStatus.VERIFIED);
        UUID pending = sitterWithService(categoryId, 100000L, true, KycStatus.PENDING);
        UUID closed = sitterWithService(categoryId, 100000L, false, KycStatus.VERIFIED);

        var ids = directory.getAll().stream().map(PublicSitterResponse::id).toList();
        assertTrue(ids.contains(verified));
        assertFalse(ids.contains(pending));
        assertFalse(ids.contains(closed));
        assertEquals(200000L, directory.getById(verified).services().get(0).basePrice());
        var error = assertThrows(ResponseStatusException.class, () -> directory.getById(pending));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    private UUID sitterWithService(UUID categoryId, long price, boolean active, KycStatus status) {
        UUID sitterId = users.create(userRequest()).getId();
        profiles.create(sitterId, new SitterProfileCreateRequest());
        var profile = profileRepository.findById(sitterId).orElseThrow();
        profile.setKycStatus(status);
        profileRepository.saveAndFlush(profile);
        SitterServiceCreateRequest request = new SitterServiceCreateRequest();
        request.setAnimalCategoryId(categoryId);
        request.setServiceType(ServiceType.BOARDING);
        request.setBasePrice(price);
        request.setIsActive(active);
        services.create(sitterId, request);
        return sitterId;
    }

    private UserCreateRequest userRequest() {
        UserCreateRequest request = new UserCreateRequest();
        request.setEmail(UUID.randomUUID() + "@example.com");
        request.setPassword("test-password");
        request.setFullName("Test user");
        return request;
    }

    private AnimalCategoryCreateRequest categoryRequest(int order) {
        AnimalCategoryCreateRequest request = new AnimalCategoryCreateRequest();
        request.setName("Cat");
        request.setSlug("cat-" + UUID.randomUUID());
        request.setDisplayOrder(order);
        return request;
    }

    private JdbcTemplate jdbc() {
        return new JdbcTemplate(dataSource);
    }

    private void assertStatus(int status, Executable action) {
        assertEquals(status, assertThrows(ResponseStatusException.class, action).getStatusCode().value());
    }

    @Configuration
    @EnableTransactionManagement
    @EnableJpaRepositories(basePackageClasses = UserRepository.class)
    @Import({UserService.class, AnimalCategoryService.class, PetService.class,
            SitterProfileService.class, SitterServiceService.class, SitterReviewService.class,
            SitterDirectoryService.class,
            AuthService.class, TokenService.class, JwtConfig.class,
            UserMapper.class, AnimalCategoryMapper.class, PetMapper.class,
            SitterProfileMapper.class, SitterServiceMapper.class, PasswordConfig.class})
    static class TestConfig {

        @Bean
        DataSource dataSource() {
            DriverManagerDataSource source = new DriverManagerDataSource();
            source.setDriverClassName("org.h2.Driver");
            source.setUrl("jdbc:h2:mem:identity_crud;MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
            return source;
        }

        @Bean
        LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
            var factory = new LocalContainerEntityManagerFactoryBean();
            factory.setDataSource(dataSource);
            factory.setPackagesToScan("com.example.identitypetservice.model");
            factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
            factory.setJpaPropertyMap(Map.of("hibernate.hbm2ddl.auto", "create-drop"));
            return factory;
        }

        @Bean
        PlatformTransactionManager transactionManager(EntityManagerFactory factory) {
            return new JpaTransactionManager(factory);
        }

        @Bean
        static MethodValidationPostProcessor methodValidationPostProcessor() {
            return new MethodValidationPostProcessor();
        }
    }
}
