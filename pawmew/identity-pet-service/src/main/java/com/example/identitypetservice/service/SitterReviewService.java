package com.example.identitypetservice.service;

import com.example.identitypetservice.dto.response.SitterApplicationResponse;
import com.example.identitypetservice.enums.KycStatus;
import com.example.identitypetservice.model.sitter_and_service.SitterProfile;
import com.example.identitypetservice.model.user_and_pet.User;
import com.example.identitypetservice.model.user_and_pet.enums.UserRole;
import com.example.identitypetservice.model.user_and_pet.enums.UserStatus;
import com.example.identitypetservice.repository.SitterProfileRepository;
import com.example.identitypetservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

// Quản trị viên xét duyệt hồ sơ người chăm
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SitterReviewService {

    private final SitterProfileRepository sitterProfileRepository;
    private final UserRepository userRepository;

    // Hồ sơ chưa gửi duyệt (DRAFT) thì không hiện
    public List<SitterApplicationResponse> getSubmitted() {
        return sitterProfileRepository.findAll().stream()
                .filter(profile -> profile.getKycStatus() != KycStatus.DRAFT)
                .sorted(Comparator.comparing((SitterProfile profile) -> profile.getUser().getCreatedAt()))
                .map(SitterReviewService::toResponse)
                .toList();
    }

    @Transactional
    public SitterApplicationResponse approve(UUID adminId, UUID sitterId) {
        SitterProfile profile = findProfile(sitterId);
        requireStatus(profile, KycStatus.PENDING, KycStatus.REJECTED);
        return review(profile, adminId, KycStatus.VERIFIED, null);
    }

    // Từ chối hồ sơ đang chờ, hoặc thu hồi hồ sơ đã duyệt
    @Transactional
    public SitterApplicationResponse reject(UUID adminId, UUID sitterId, String reason) {
        SitterProfile profile = findProfile(sitterId);
        requireStatus(profile, KycStatus.PENDING, KycStatus.VERIFIED);
        return review(profile, adminId, KycStatus.REJECTED, reason.trim());
    }

    private SitterApplicationResponse review(SitterProfile profile, UUID adminId, KycStatus status, String reason) {
        User admin = userRepository.findById(adminId)
                .filter(user -> user.getRole() == UserRole.ADMIN && user.getStatus() == UserStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Chỉ quản trị viên được duyệt hồ sơ"));
        profile.setKycStatus(status);
        profile.setKycReviewedBy(admin);
        profile.setKycReviewedAt(Instant.now());
        profile.setKycRejectionReason(reason);
        return toResponse(sitterProfileRepository.saveAndFlush(profile));
    }

    private SitterProfile findProfile(UUID userId) {
        return sitterProfileRepository.findById(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ người chăm"));
    }

    private static void requireStatus(SitterProfile profile, KycStatus... allowed) {
        if (!List.of(allowed).contains(profile.getKycStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Trạng thái hồ sơ đã thay đổi, bạn tải lại trang nha");
        }
    }

    private static SitterApplicationResponse toResponse(SitterProfile profile) {
        User user = profile.getUser();
        return new SitterApplicationResponse(profile.getUserId(), user.getFullName(), user.getEmail(), user.getPhone(),
                profile.getBio(), profile.getCertifications(), profile.getExperienceYears(), profile.getProvince(),
                profile.getDistrict(), profile.getAddressDetail(), List.copyOf(profile.getKycDocumentUrls() == null
                ? List.of() : profile.getKycDocumentUrls()), profile.getKycStatus(), profile.getKycRejectionReason(),
                profile.getKycReviewedAt());
    }
}
