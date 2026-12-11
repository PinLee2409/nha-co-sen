package com.example.identitypetservice.model.user_and_pet;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.UUID;


@Entity
@Table(name = "animal_categories")
@Getter
@Setter
@NoArgsConstructor
public class AnimalCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120, unique = true)
    private String slug;

    @Size(max = 255)
    @Column(name = "icon_url", length = 255)
    private String iconUrl;

    @Column(columnDefinition = "text")
    private String description;

    @NotNull
    @Column(name = "display_order", nullable = false)
    @ColumnDefault("0")
    private Integer displayOrder = 0; //thứ tự hiển thị loài trên giao diện ví dụ :chó=1,mèo=2,...

    @NotNull
    @Column(name = "is_active", nullable = false)
    @ColumnDefault("true")
    private Boolean isActive = true;
}
