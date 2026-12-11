package com.example.identitypetservice.model.sitter_and_service;

import com.example.identitypetservice.enums.KycStatus;
import com.example.identitypetservice.model.user_and_pet.User;
import com.example.identitypetservice.model.user_and_pet.enums.UserRole;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SitterProfileTests {

    @Test
    void sharesUserIdAndPersistsJsonPhotosAndReviewer() {
        Configuration configuration = new Configuration()
                .addAnnotatedClass(User.class)
                .addAnnotatedClass(SitterProfile.class);
        configuration.setProperty("hibernate.connection.url",
                "jdbc:h2:mem:sitter_profile;MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        configuration.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        configuration.setProperty("hibernate.hbm2ddl.auto", "create-drop");

        try (var factory = configuration.buildSessionFactory(); var session = factory.openSession()) {
            var transaction = session.beginTransaction();
            User sitter = newUser("sitter@example.com", UserRole.PET_SITTER);
            User admin = newUser("admin@example.com", UserRole.ADMIN);
            session.persist(sitter);
            session.persist(admin);

            SitterProfile profile = new SitterProfile();
            profile.setUser(sitter);
            profile.setFacilityPhotoUrls(List.of("https://example.com/room-1.jpg"));
            profile.setKycDocumentUrls(List.of("https://example.com/document-1.jpg"));
            session.persist(profile);
            session.flush();
            assertEquals(sitter.getId(), profile.getUserId());
            session.clear();

            SitterProfile saved = session.find(SitterProfile.class, sitter.getId());
            assertEquals(sitter.getId(), saved.getUser().getId());
            assertEquals(List.of("https://example.com/room-1.jpg"), saved.getFacilityPhotoUrls());
            assertEquals(List.of("https://example.com/document-1.jpg"), saved.getKycDocumentUrls());
            assertEquals(KycStatus.DRAFT, saved.getKycStatus());
            assertTrue(saved.getIsAcceptingBookings());
            assertNull(saved.getKycReviewedBy());

            saved.setKycReviewedBy(session.getReference(User.class, admin.getId()));
            saved.setKycStatus(KycStatus.VERIFIED);
            session.flush();
            session.clear();
            SitterProfile reviewed = session.find(SitterProfile.class, sitter.getId());
            assertEquals(admin.getId(), reviewed.getKycReviewedBy().getId());
            assertEquals(KycStatus.VERIFIED, reviewed.getKycStatus());
            transaction.commit();
        }
    }

    private User newUser(String email, UserRole role) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash("test-only-hash");
        user.setFullName("Test user");
        user.setRole(role);
        return user;
    }
}
