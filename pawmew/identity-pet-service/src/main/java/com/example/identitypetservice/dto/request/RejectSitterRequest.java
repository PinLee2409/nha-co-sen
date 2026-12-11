package com.example.identitypetservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectSitterRequest(@NotBlank @Size(max = 1000) String reason) {
}
