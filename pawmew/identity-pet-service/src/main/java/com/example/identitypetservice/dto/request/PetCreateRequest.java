package com.example.identitypetservice.dto.request;

import jakarta.validation.constraints.*;
import java.util.UUID;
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
public class PetCreateRequest {

    @NotNull
    private UUID animalCategoryId;

    @NotBlank
    @Size(max = 100)
    private String name;

    @Size(max = 100)
    private String breed;

    private PetGender gender;

    private Boolean isNeutered;

    @PastOrPresent
    private LocalDate birthDate;

    @Positive
    @Digits(integer = 3, fraction = 2)
    private BigDecimal weightKg;

    @NotNull
    private VaccinationStatus vaccinationStatus = VaccinationStatus.UNKNOWN;

    private String medicalNotes;

    @Size(max = 255)
    private String avatar;
}
