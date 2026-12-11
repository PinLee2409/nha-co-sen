package com.example.identitypetservice.dto.response;

import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AnimalCategoryResponse {

    private UUID id;

    private String name;

    private String slug;

    private String iconUrl;

    private String description;

    private Integer displayOrder;

    private Boolean isActive;
}
