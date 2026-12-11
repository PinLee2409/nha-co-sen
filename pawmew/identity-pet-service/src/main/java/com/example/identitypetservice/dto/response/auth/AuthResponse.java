package com.example.identitypetservice.dto.response.auth;

import com.example.identitypetservice.dto.response.UserResponse;

public record AuthResponse(String accessToken, String tokenType, UserResponse user) {

    public static AuthResponse bearer(String accessToken, UserResponse user) {
        return new AuthResponse(accessToken, "Bearer", user);
    }
}
