package com.example.identitypetservice.dto.response;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import com.example.identitypetservice.enums.KycStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Public profile; excludes detailed address, KYC documents and bank information. */
@Getter
@Setter
@NoArgsConstructor
public class SitterProfileResponse {

    private UUID userId;

    private String bio;

    private String certifications;

    private Integer experienceYears;

    private String province;

    private String district;

    private List<String> facilityPhotoUrls;

    private KycStatus kycStatus;

    private Boolean isAcceptingBookings;

    private Long ratingSum;

    private Integer ratingCount;

    private BigDecimal rating;
}
