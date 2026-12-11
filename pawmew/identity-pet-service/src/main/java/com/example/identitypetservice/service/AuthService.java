package com.example.identitypetservice.service;

import com.example.identitypetservice.dto.request.UserCreateRequest;
import com.example.identitypetservice.dto.request.auth.LoginRequest;
import com.example.identitypetservice.dto.response.UserResponse;
import com.example.identitypetservice.dto.response.auth.AuthResponse;
import com.example.identitypetservice.mapper.UserMapper;
import com.example.identitypetservice.model.user_and_pet.User;
import com.example.identitypetservice.model.user_and_pet.enums.UserRole;
import com.example.identitypetservice.model.user_and_pet.enums.UserStatus;
import com.example.identitypetservice.repository.UserRepository;
import com.example.identitypetservice.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    // Đăng ký xong là đăng nhập luôn. Tài khoản mới luôn là CUSTOMER.
    public AuthResponse register(UserCreateRequest request) {
        UserResponse user = userService.create(request);
        return AuthResponse.bearer(tokenService.issue(user.getId(), user.getRole()), user);
    }

    // Đăng nhập thường: tài khoản quản trị không vào được
    public AuthResponse login(LoginRequest request) {
        return signIn(request, false);
    }

    // Đăng nhập trang quản trị: chỉ tài khoản quản trị
    public AuthResponse adminLogin(LoginRequest request) {
        return signIn(request, true);
    }

    private AuthResponse signIn(LoginRequest request, boolean asAdmin) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);
        // BCrypt chỉ nhận tối đa 72 byte
        if (user == null
                || request.password().getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())
                || (user.getRole() == UserRole.ADMIN) != asAdmin) {
            // Một câu chung để không lộ email nào đã đăng ký, email nào là quản trị
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tài khoản không hoạt động");
        }
        return AuthResponse.bearer(tokenService.issue(user.getId(), user.getRole()), userMapper.toResponse(user));
    }
}
