package com.example.identitypetservice.dto.request;

import jakarta.validation.constraints.*;
import java.util.UUID;
import java.math.BigDecimal;
import com.example.identitypetservice.enums.ServiceType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SitterServiceCreateRequest {

    @NotNull
    private UUID animalCategoryId;

    @NotNull
    private ServiceType serviceType;

    @NotNull
    @Positive
    private Long basePrice;

    @Min(15)
    @Max(480)
    private Integer durationMinutes;

    @Positive
    @Digits(integer = 3, fraction = 2)
    private BigDecimal maxPetWeightKg;

    private String description;

    @NotNull
    private Boolean isActive = true;

    @JsonIgnore
    @AssertTrue(message = "BOARDING must omit durationMinutes; other service types must provide it")
    public boolean isDurationValid() {
        if (serviceType == null) {
            return true;
        }
        return serviceType == ServiceType.BOARDING
                ? durationMinutes == null
                : durationMinutes != null;
    }

}
