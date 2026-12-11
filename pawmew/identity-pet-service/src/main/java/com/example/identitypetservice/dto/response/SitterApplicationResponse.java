package com.example.identitypetservice.dto.response;

import com.example.identitypetservice.enums.KycStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

// Hồ sơ người chăm như quản trị viên cần xem; không kèm tài khoản ngân hàng
public record SitterApplicationResponse(
        UUID userId,
        String fullName,
        String email,
        String phone,
        String bio,
        String certifications,
        Integer experienceYears,
        String province,
        String district,
        String addressDetail,
        List<String> kycDocumentUrls,
        KycStatus kycStatus,
        String kycRejectionReason,
        Instant kycReviewedAt) {
}
