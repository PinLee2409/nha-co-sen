package com.example.identitypetservice.dto.request;

import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SitterProfileCreateRequest {

    private String bio;

    private String certifications;

    @NotNull
    @PositiveOrZero
    private Integer experienceYears = 0;

    @Size(max = 100)
    private String province;

    @Size(max = 100)
    private String district;

    @Size(max = 300)
    private String addressDetail;

    @NotNull
    private List<@NotBlank String> facilityPhotoUrls = new ArrayList<>();

    @NotNull
    private List<@NotBlank String> kycDocumentUrls = new ArrayList<>();

    @Size(max = 255)
    private String bankName;

    @Size(max = 255)
    private String bankNo;

    @Size(max = 255)
    private String bankHolder;

    @NotNull
    private Boolean isAcceptingBookings = true;
}
