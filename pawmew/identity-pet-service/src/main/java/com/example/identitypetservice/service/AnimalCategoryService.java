package com.example.identitypetservice.service;

import com.example.identitypetservice.dto.request.AnimalCategoryCreateRequest;
import com.example.identitypetservice.dto.request.AnimalCategoryUpdateRequest;
import com.example.identitypetservice.dto.response.AnimalCategoryResponse;
import com.example.identitypetservice.mapper.AnimalCategoryMapper;
import com.example.identitypetservice.model.user_and_pet.AnimalCategory;
import com.example.identitypetservice.repository.AnimalCategoryRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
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
public class AnimalCategoryService {

    private final AnimalCategoryRepository animalCategoryRepository;
    private final AnimalCategoryMapper animalCategoryMapper;

    // Thêm
    @Transactional
    public AnimalCategoryResponse create(@NotNull @Valid AnimalCategoryCreateRequest request) {
        if (animalCategoryRepository.existsBySlug(request.getSlug())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Slug đã tồn tại");
        }
        AnimalCategory category = animalCategoryMapper.toEntity(request);
        return animalCategoryMapper.toResponse(animalCategoryRepository.saveAndFlush(category));
    }

    // Xem tất cả
    public List<AnimalCategoryResponse> getAll() {
        List<AnimalCategoryResponse> responses = new ArrayList<>();
        for (AnimalCategory category : animalCategoryRepository.findAll(Sort.by("displayOrder"))) {
            responses.add(animalCategoryMapper.toResponse(category));
        }
        return responses;
    }

    // Xem các danh mục đang hoạt động
    public List<AnimalCategoryResponse> getActive() {
        List<AnimalCategoryResponse> responses = new ArrayList<>();
        for (AnimalCategory category : animalCategoryRepository.findAllByIsActiveTrueOrderByDisplayOrderAsc()) {
            responses.add(animalCategoryMapper.toResponse(category));
        }
        return responses;
    }

    // Xem chi tiết
    public AnimalCategoryResponse getById(@NotNull UUID id) {
        return animalCategoryMapper.toResponse(findCategory(id));
    }

    // Sửa
    @Transactional
    public AnimalCategoryResponse update(@NotNull UUID id, @NotNull @Valid AnimalCategoryUpdateRequest request) {
        AnimalCategory category = findCategory(id);
        if (animalCategoryRepository.existsBySlugAndIdNot(request.getSlug(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Slug đã tồn tại");
        }
        animalCategoryMapper.updateEntity(request, category);
        return animalCategoryMapper.toResponse(animalCategoryRepository.saveAndFlush(category));
    }

    // Xóa
    @Transactional
    public void delete(@NotNull UUID id) {
        AnimalCategory category = findCategory(id);
        category.setIsActive(false);
        animalCategoryRepository.save(category);
    }

    // Các hàm hỗ trợ kiểm tra dữ liệu
    private AnimalCategory findCategory(UUID id) {
        return animalCategoryRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy danh mục loài"));
    }
}
