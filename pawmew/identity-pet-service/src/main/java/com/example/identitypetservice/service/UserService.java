package com.example.identitypetservice.service;

import com.example.identitypetservice.dto.request.UserCreateRequest;
import com.example.identitypetservice.dto.request.UserUpdateRequest;
import com.example.identitypetservice.dto.response.UserResponse;
import com.example.identitypetservice.mapper.UserMapper;
import com.example.identitypetservice.model.user_and_pet.User;
import com.example.identitypetservice.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Thêm
    @Transactional
    public UserResponse create(@NotNull @Valid UserCreateRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email đã được sử dụng");
        }
        String phone = normalizePhone(request.getPhone());
        checkPhone(phone, null);
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mật khẩu vượt quá 72 byte UTF-8");
        }
        User user = userMapper.toEntity(request);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        return userMapper.toResponse(userRepository.saveAndFlush(user));
    }

    // Xem tất cả
    public List<UserResponse> getAll() {
        List<UserResponse> responses = new ArrayList<>();
        for (User user : userRepository.findAll()) {
            responses.add(userMapper.toResponse(user));
        }
        return responses;
    }

    // Xem chi tiết
    public UserResponse getById(@NotNull UUID id) {
        return userMapper.toResponse(findUser(id));
    }

    // Sửa
    @Transactional
    public UserResponse update(@NotNull UUID id, @NotNull @Valid UserUpdateRequest request) {
        User user = findUser(id);
        String phone = normalizePhone(request.getPhone());
        checkPhone(phone, id);
        userMapper.updateEntity(request, user);
        user.setPhone(phone);
        return userMapper.toResponse(userRepository.saveAndFlush(user));
    }

    // Xóa mềm
    @Transactional
    public void delete(@NotNull UUID id) {
        userRepository.delete(findUser(id));
    }

    // Các hàm hỗ trợ kiểm tra dữ liệu
    private User findUser(UUID id) {
        return userRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"));
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        return phone.trim();
    }

    private void checkPhone(String phone, UUID id) {
        if (phone == null) {
            return;
        }
        boolean exists;
        if (id == null) {
            exists = userRepository.existsByPhone(phone);
        } else {
            exists = userRepository.existsByPhoneAndIdNot(phone, id);
        }
        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Số điện thoại đã được sử dụng");
        }
    }
}
