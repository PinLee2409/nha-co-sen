package com.example.identitypetservice.model.sitter_and_service;

import com.example.identitypetservice.enums.ServiceType;
import com.example.identitypetservice.model.user_and_pet.AnimalCategory;
import com.example.identitypetservice.model.user_and_pet.User;
import com.example.identitypetservice.model.user_and_pet.enums.UserRole;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SitterServiceTests {

    @Test
    void persistsServiceRelationsAndSoftDeletesOnlyTheService() {
        try (var factory = newSessionFactory(); var session = factory.openSession()) {
            var transaction = session.beginTransaction();
            User user = new User();
            user.setEmail("sitter-service@example.com");
            user.setPasswordHash("test-only-hash");
            user.setFullName("Test sitter");
            user.setRole(UserRole.PET_SITTER);
            session.persist(user);

            SitterProfile sitter = new SitterProfile();
            sitter.setUser(user);
            session.persist(sitter);
            AnimalCategory category = new AnimalCategory();
            category.setName("Cat");
            category.setSlug("cat");
            session.persist(category);

            SitterService service = new SitterService();
            service.setSitter(sitter);
            service.setAnimalCategory(category);
            service.setServiceType(ServiceType.BOARDING);
            service.setBasePrice(150000L);
            service.setMaxPetWeightKg(new BigDecimal("10.00"));
            session.persist(service);
            session.flush();
            session.clear();

            SitterService saved = session.find(SitterService.class, service.getId());
            assertEquals(user.getId(), saved.getSitter().getUserId());
            assertEquals(category.getId(), saved.getAnimalCategory().getId());
            assertEquals(150000L, saved.getBasePrice());
            assertTrue(saved.getIsActive());
            assertNull(saved.getDurationMinutes());

            saved.setServiceType(ServiceType.WALKING);
            saved.setDurationMinutes(30);
            session.flush();
            session.clear();
            assertEquals(30, session.find(SitterService.class, service.getId()).getDurationMinutes());

            session.remove(session.find(SitterService.class, service.getId()));
            session.flush();
            session.clear();
            assertNull(session.find(SitterService.class, service.getId()));
            assertNotNull(session.find(SitterProfile.class, sitter.getUserId()));
            assertNotNull(session.find(AnimalCategory.class, category.getId()));
            assertEquals(1L, session.createNativeQuery(
                    "select count(*) from sitter_services where id = :id and deleted_at is not null", Long.class)
                    .setParameter("id", service.getId()).getSingleResult());
            transaction.commit();

            // A non-boarding service must supply a duration, even when SQL bypasses Java validation.
            var invalidTransaction = session.beginTransaction();
            assertThrows(ConstraintViolationException.class, () -> session.createNativeMutationQuery(
                    "update sitter_services set duration_minutes = null where id = :id")
                    .setParameter("id", service.getId()).executeUpdate());
            invalidTransaction.rollback();
        }
    }

    private SessionFactory newSessionFactory() {
        Configuration configuration = new Configuration()
                .addAnnotatedClass(User.class)
                .addAnnotatedClass(AnimalCategory.class)
                .addAnnotatedClass(SitterProfile.class)
                .addAnnotatedClass(SitterService.class);
        configuration.setProperty("hibernate.connection.url",
                "jdbc:h2:mem:sitter_service;MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        configuration.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        configuration.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        return configuration.buildSessionFactory();
    }
}
