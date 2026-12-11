package com.example.identitypetservice.model.user_and_pet;

import com.example.identitypetservice.model.user_and_pet.enums.PetGender;
import com.example.identitypetservice.model.user_and_pet.enums.VaccinationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "pets")
@SQLDelete(sql = "UPDATE pets SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at is null")
@Getter
@Setter
@NoArgsConstructor
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "animal_category_id", nullable = false)
    private AnimalCategory animalCategory;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 100)
    private String breed;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PetGender gender;

    @Column(name = "is_neutered")
    private Boolean isNeutered;

    @PastOrPresent
    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Positive
    @Digits(integer = 3, fraction = 2)
    @Column(name = "weight_kg", precision = 5, scale = 2,
            check = @CheckConstraint(constraint = "weight_kg > 0"))
    private BigDecimal weightKg;

    @Enumerated(EnumType.STRING)
    @Column(name = "vaccination_status", nullable = false, length = 20)
    @ColumnDefault("'UNKNOWN'")
    private VaccinationStatus vaccinationStatus = VaccinationStatus.UNKNOWN;

    @Column(name = "medical_notes", columnDefinition = "text")
    private String medicalNotes;

    @Column(length = 255)
    private String avatar;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false,
            columnDefinition = "timestamp with time zone")
    @ColumnDefault("CURRENT_TIMESTAMP")
    private Instant createdAt;

    @Column(name = "deleted_at", columnDefinition = "timestamp with time zone")
    private Instant deletedAt;
}
