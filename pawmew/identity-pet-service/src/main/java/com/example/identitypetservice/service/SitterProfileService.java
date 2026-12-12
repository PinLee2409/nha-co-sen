package com.example.identitypetservice.service;

import com.example.identitypetservice.dto.request.SitterProfileCreateRequest;
import com.example.identitypetservice.dto.request.SitterProfileUpdateRequest;
import com.example.identitypetservice.dto.response.SitterProfilePrivateResponse;
import com.example.identitypetservice.dto.response.SitterProfileResponse;
import com.example.identitypetservice.enums.KycStatus;
import com.example.identitypetservice.mapper.SitterProfileMapper;
import com.example.identitypetservice.model.sitter_and_service.SitterProfile;
import com.example.identitypetservice.model.user_and_pet.User;
import com.example.identitypetservice.model.user_and_pet.enums.UserRole;
import com.example.identitypetservice.model.user_and_pet.enums.UserStatus;
import com.example.identitypetservice.repository.SitterProfileRepository;
import com.example.identitypetservice.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import java.util.UUID;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SitterProfileService {

    private final SitterProfileRepository sitterProfileRepository;
    private final UserRepository userRepository;
    private final SitterProfileMapper sitterProfileMapper;

    // Thêm (userId lấy từ tài khoản đã xác thực)
    @Transactional
    public SitterProfilePrivateResponse create(@NotNull UUID userId,
                                               @NotNull @Valid SitterProfileCreateRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tài khoản không hoạt động");
        }
        if (sitterProfileRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Người dùng đã có hồ sơ người chăm");
        }
        SitterProfile profile = sitterProfileMapper.toEntity(request);
        profile.setUser(user);
        // Đăng ký là gửi hồ sơ chờ duyệt luôn
        profile.setKycStatus(KycStatus.PENDING);
        if (user.getRole() == UserRole.CUSTOMER) {
            user.setRole(UserRole.PET_SITTER);
        }
        return sitterProfileMapper.toPrivateResponse(sitterProfileRepository.saveAndFlush(profile));
    }

    // booking-service gửi tổng sao và số đánh giá đang hiển thị, ở đây chỉ chia trung bình
    @Transactional
    public void updateRating(UUID userId, long ratingSum, int ratingCount) {
        if (ratingCount < 0 || ratingSum < ratingCount || ratingSum > 5L * ratingCount) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tổng điểm không khớp số đánh giá");
        }
        SitterProfile profile = findProfile(userId);
        profile.setRatingSum(ratingSum);
        profile.setRatingCount(ratingCount);
        profile.setRating(ratingCount == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(ratingSum).divide(BigDecimal.valueOf(ratingCount), 2, RoundingMode.HALF_UP));
    }

    // Xem tất cả
    public List<SitterProfileResponse> getAll() {
        List<SitterProfileResponse> responses = new ArrayList<>();
        for (SitterProfile profile : sitterProfileRepository.findAll()) {
            responses.add(sitterProfileMapper.toResponse(profile));
        }
        return responses;
    }

    // Xem chi tiết công khai
    public SitterProfileResponse getById(@NotNull UUID userId) {
        return sitterProfileMapper.toResponse(findProfile(userId));
    }

    // Xem chi tiết riêng tư: Controller cần kiểm tra quyền chính chủ hoặc admin
    public SitterProfilePrivateResponse getPrivateByUserId(@NotNull UUID userId) {
        return sitterProfileMapper.toPrivateResponse(findProfile(userId));
    }

    // Sửa
    @Transactional
    public SitterProfilePrivateResponse update(@NotNull UUID userId,
                                               @NotNull @Valid SitterProfileUpdateRequest request) {
        SitterProfile profile = findProfile(userId);
        boolean documentsChanged = !Objects.equals(profile.getKycDocumentUrls(), request.getKycDocumentUrls())
                || !Objects.equals(profile.getCertifications(), request.getCertifications());
        sitterProfileMapper.updateEntity(request, profile);
        // Giấy tờ mới cần được xét duyệt lại; hồ sơ chưa gửi hoặc bị từ chối thì lưu là gửi lại.
        if (documentsChanged || profile.getKycStatus() == KycStatus.DRAFT
                || profile.getKycStatus() == KycStatus.REJECTED) {
            profile.setKycStatus(KycStatus.PENDING);
            profile.setKycReviewedBy(null);
            profile.setKycReviewedAt(null);
            profile.setKycRejectionReason(null);
        }
        return sitterProfileMapper.toPrivateResponse(sitterProfileRepository.saveAndFlush(profile));
    }

    // Xóa: tắt nhận đơn, giữ lại hồ sơ và các dịch vụ liên quan
    @Transactional
    public void delete(@NotNull UUID userId) {
        SitterProfile profile = findProfile(userId);
        profile.setIsAcceptingBookings(false);
        sitterProfileRepository.save(profile);
    }

    // Các hàm hỗ trợ kiểm tra dữ liệu
    private SitterProfile findProfile(UUID userId) {
        return sitterProfileRepository.findById(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy hồ sơ người chăm"));
    }
}
