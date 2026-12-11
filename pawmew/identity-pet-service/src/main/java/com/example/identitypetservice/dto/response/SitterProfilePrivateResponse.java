package com.example.identitypetservice.dto.response;

import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import com.example.identitypetservice.enums.KycStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Private profile for its owner or an authorized administrator only. */
@Getter
@Setter
@NoArgsConstructor
public class SitterProfilePrivateResponse {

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

    private String addressDetail;

    private List<String> kycDocumentUrls;

    private String bankName;

    private String bankNo;

    private String bankHolder;

    private UUID kycReviewedById;

    private String kycRejectionReason;
}
