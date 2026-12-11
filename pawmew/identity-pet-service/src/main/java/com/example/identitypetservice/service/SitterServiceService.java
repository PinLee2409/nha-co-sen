package com.example.identitypetservice.service;

import com.example.identitypetservice.dto.request.SitterServiceCreateRequest;
import com.example.identitypetservice.dto.request.SitterServiceUpdateRequest;
import com.example.identitypetservice.dto.response.PriceResponse;
import com.example.identitypetservice.dto.response.SitterServiceResponse;
import com.example.identitypetservice.mapper.SitterServiceMapper;
import com.example.identitypetservice.model.sitter_and_service.SitterProfile;
import com.example.identitypetservice.model.sitter_and_service.SitterService;
import com.example.identitypetservice.model.user_and_pet.AnimalCategory;
import com.example.identitypetservice.model.user_and_pet.User;
import com.example.identitypetservice.model.user_and_pet.enums.UserStatus;
import com.example.identitypetservice.repository.AnimalCategoryRepository;
import com.example.identitypetservice.repository.SitterProfileRepository;
import com.example.identitypetservice.repository.SitterServiceRepository;
import com.example.identitypetservice.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SitterServiceService {

    private final SitterServiceRepository sitterServiceRepository;
    private final SitterProfileRepository sitterProfileRepository;
    private final AnimalCategoryRepository animalCategoryRepository;
    private final UserRepository userRepository;
    private final SitterServiceMapper sitterServiceMapper;

    // Thêm (sitterId lấy từ tài khoản đã xác thực)
    @Transactional
    public SitterServiceResponse create(@NotNull UUID sitterId,
                                        @NotNull @Valid SitterServiceCreateRequest request) {
        SitterProfile sitter = findSitter(sitterId);
        AnimalCategory category = findCategory(request.getAnimalCategoryId());
        checkActive(category);
        if (sitterServiceRepository.existsBySitter_UserIdAndAnimalCategory_IdAndServiceType(
                sitterId, category.getId(), request.getServiceType())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Dịch vụ cho loài này đã tồn tại");
        }
        SitterService service = sitterServiceMapper.toEntity(request);
        service.setSitter(sitter);
        service.setAnimalCategory(category);
        return sitterServiceMapper.toResponse(sitterServiceRepository.saveAndFlush(service));
    }

    // Xem tất cả dịch vụ của một người chăm
    public List<SitterServiceResponse> getAll(@NotNull UUID sitterId) {
        List<SitterServiceResponse> responses = new ArrayList<>();
        for (SitterService service : sitterServiceRepository.findAllBySitter_UserId(sitterId)) {
            responses.add(sitterServiceMapper.toResponse(service));
        }
        return responses;
    }

    // Bảng giá công khai
    public List<PriceResponse> getLowestPrices() {
        return sitterServiceRepository.findLowestPrices();
    }

    // Xem chi tiết
    public SitterServiceResponse getById(@NotNull UUID id) {
        SitterService service = sitterServiceRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy dịch vụ"));
        return sitterServiceMapper.toResponse(service);
    }

    // Sửa
    @Transactional
    public SitterServiceResponse update(@NotNull UUID sitterId, @NotNull UUID id,
                                        @NotNull @Valid SitterServiceUpdateRequest request) {
        findSitter(sitterId);
        SitterService service = findOwnedService(sitterId, id);
        AnimalCategory category = findCategory(request.getAnimalCategoryId());
        if (!category.getId().equals(service.getAnimalCategory().getId())
                || Boolean.TRUE.equals(request.getIsActive())) {
            checkActive(category);
        }
        if (sitterServiceRepository.existsBySitter_UserIdAndAnimalCategory_IdAndServiceTypeAndIdNot(
                sitterId, category.getId(), request.getServiceType(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Dịch vụ cho loài này đã tồn tại");
        }
        sitterServiceMapper.updateEntity(request, service);
        service.setAnimalCategory(category);
        return sitterServiceMapper.toResponse(sitterServiceRepository.saveAndFlush(service));
    }

    // Xóa mềm
    @Transactional
    public void delete(@NotNull UUID sitterId, @NotNull UUID id) {
        sitterServiceRepository.delete(findOwnedService(sitterId, id));
    }

    // Các hàm hỗ trợ kiểm tra dữ liệu
    private SitterService findOwnedService(UUID sitterId, UUID id) {
        return sitterServiceRepository.findByIdAndSitter_UserId(id, sitterId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy dịch vụ của bạn"));
    }

    private SitterProfile findSitter(UUID sitterId) {
        User user = userRepository.findById(sitterId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tài khoản không hoạt động");
        }
        return sitterProfileRepository.findById(sitterId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Chưa có hồ sơ người chăm"));
    }

    private AnimalCategory findCategory(UUID id) {
        return animalCategoryRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy danh mục loài"));
    }

    private void checkActive(AnimalCategory category) {
        if (!Boolean.TRUE.equals(category.getIsActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Danh mục loài đã ngừng hoạt động");
        }
    }
}
