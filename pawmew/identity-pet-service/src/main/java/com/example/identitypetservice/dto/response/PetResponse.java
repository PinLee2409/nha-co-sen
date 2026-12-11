package com.example.identitypetservice.dto.response;

import java.util.UUID;
import java.time.Instant;
import java.time.LocalDate;
import java.math.BigDecimal;
import com.example.identitypetservice.model.user_and_pet.enums.PetGender;
import com.example.identitypetservice.model.user_and_pet.enums.VaccinationStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PetResponse {

    private UUID id;

    private UUID ownerId;

    private UUID animalCategoryId;

    private String animalCategoryName;

    private String name;

    private String breed;

    private PetGender gender;

    private Boolean isNeutered;

    private LocalDate birthDate;

    private BigDecimal weightKg;

    private VaccinationStatus vaccinationStatus;

    private String medicalNotes;

    private String avatar;

    private Instant createdAt;
}
