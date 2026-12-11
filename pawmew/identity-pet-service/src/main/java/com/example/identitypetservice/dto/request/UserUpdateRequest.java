package com.example.identitypetservice.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserUpdateRequest {

    @NotBlank
    @Size(max = 255)
    private String fullName;

    @Size(max = 255)
    private String avatarUrl;

    @Size(max = 20)
    private String phone;
}
