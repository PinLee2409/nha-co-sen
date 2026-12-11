package com.example.identitypetservice.model.user_and_pet;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class UserAndPetModelTests {

    @Test
    void persistsTwoPetsForOneOwnerAndSoftDeletesWithoutRemovingOwnerOrCategory() {
        Configuration configuration = new Configuration()
                .addAnnotatedClass(User.class)
                .addAnnotatedClass(AnimalCategory.class)
                .addAnnotatedClass(Pet.class);
        configuration.setProperty("hibernate.connection.url", "jdbc:h2:mem:user_and_pet;DB_CLOSE_DELAY=-1");
        configuration.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        configuration.setProperty("hibernate.hbm2ddl.auto", "create-drop");

        try (var factory = configuration.buildSessionFactory(); var session = factory.openSession()) {
            var transaction = session.beginTransaction();
            User owner = new User();
            owner.setEmail("an@example.com");
            owner.setPasswordHash("test-only-hash");
            owner.setFullName("An");
            AnimalCategory category = new AnimalCategory();
            category.setName("Cat");
            category.setSlug("cat");
            session.persist(owner);
            session.persist(category);

            Pet miu = new Pet();
            miu.setName("Miu");
            miu.setOwner(owner);
            miu.setAnimalCategory(category);
            Pet mun = new Pet();
            mun.setName("Mun");
            mun.setOwner(owner);
            mun.setAnimalCategory(category);
            session.persist(miu);
            session.persist(mun);
            session.flush();
            assertNotEquals(miu.getId(), mun.getId());
            assertNotEquals(owner.getId(), miu.getId());
            assertNotNull(owner.getCreatedAt());
            assertNotNull(owner.getUpdatedAt());
            assertNotNull(miu.getCreatedAt());
            assertEquals(2L, session.createQuery(
                    "select count(p) from Pet p where p.owner.id = :ownerId", Long.class)
                    .setParameter("ownerId", owner.getId()).getSingleResult());

            session.remove(miu);
            session.flush();
            session.clear();
            assertNull(session.find(Pet.class, miu.getId()));
            assertNotNull(session.find(Pet.class, mun.getId()));
            assertNotNull(session.find(User.class, owner.getId()));
            assertNotNull(session.find(AnimalCategory.class, category.getId()));
            assertEquals(1L, session.createNativeQuery(
                    "select count(*) from pets where id = :id and deleted_at is not null", Long.class)
                    .setParameter("id", miu.getId()).getSingleResult());

            session.remove(session.find(User.class, owner.getId()));
            session.flush();
            session.clear();
            assertNull(session.find(User.class, owner.getId()));
            assertEquals(1L, session.createNativeQuery(
                    "select count(*) from users where id = :id and deleted_at is not null", Long.class)
                    .setParameter("id", owner.getId()).getSingleResult());
            transaction.commit();
        }
    }

    @Test
    void generatesPostgresSchemaWithForeignKeysWithoutUnconditionalAccountUniqueness() {
        StringWriter ddl = new StringWriter();
        Configuration configuration = new Configuration()
                .addAnnotatedClass(User.class)
                .addAnnotatedClass(AnimalCategory.class)
                .addAnnotatedClass(Pet.class);
        configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        configuration.setProperty("hibernate.boot.allow_jdbc_metadata_access", "false");
        configuration.setProperty("jakarta.persistence.schema-generation.database.action", "none");
        configuration.setProperty("jakarta.persistence.schema-generation.scripts.action", "create");
        configuration.getProperties().put(
                "jakarta.persistence.schema-generation.scripts.create-target", ddl);

        // Generate actual Hibernate DDL without connecting to the local database.
        try (var factory = configuration.buildSessionFactory()) {
            assertNotNull(factory.getMetamodel().entity(Pet.class));
        }

        String schema = ddl.toString().toLowerCase();
        assertTrue(schema.contains("create table users"), schema);
        assertTrue(schema.contains("create table animal_categories"), schema);
        assertTrue(schema.contains("create table pets"), schema);
        assertTrue(schema.contains("id uuid"), schema);
        assertTrue(schema.contains("weight_kg numeric(5,2)"), schema);
        assertTrue(schema.contains("timestamp with time zone"), schema);
        assertTrue(schema.contains("foreign key (owner_id) references users"), schema);
        assertTrue(schema.contains("foreign key (animal_category_id) references animal_categories"), schema);
        // Unconditional uniqueness would prevent reusing a deleted account's details.
        assertFalse(schema.contains("unique (email)"), schema);
        assertFalse(schema.contains("unique (phone)"), schema);
        assertTrue(schema.contains("weight_kg > 0"), schema);
        assertTrue(schema.contains("unique (slug)")
                || schema.contains("slug varchar(120) not null unique"), schema);
    }

    @Test
    void rejectsFutureBirthDateAndInvalidWeightButAllowsUnknownOptionalDetails() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            Pet pet = new Pet();
            pet.setName("Miu");
            pet.setOwner(new User());
            pet.setAnimalCategory(new AnimalCategory());
            assertTrue(validator.validate(pet).isEmpty());

            pet.setBirthDate(LocalDate.now().plusDays(1));
            pet.setWeightKg(BigDecimal.ZERO);
            Set<String> invalidFields = validator.validate(pet).stream()
                    .map(violation -> violation.getPropertyPath().toString())
                    .collect(Collectors.toSet());
            assertEquals(Set.of("birthDate", "weightKg"), invalidFields);

            pet.setBirthDate(LocalDate.now());
            pet.setWeightKg(new BigDecimal("4.25"));
            assertTrue(validator.validate(pet).isEmpty());

            pet.setWeightKg(new BigDecimal("1000.00"));
            assertFalse(validator.validate(pet).isEmpty());
        }
    }
}
