package com.example.identitypetservice.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AnimalCategoryUpdateRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Size(max = 120)
    private String slug;

    @Size(max = 255)
    private String iconUrl;

    private String description;

    @NotNull
    private Integer displayOrder;

    @NotNull
    private Boolean isActive;
}
