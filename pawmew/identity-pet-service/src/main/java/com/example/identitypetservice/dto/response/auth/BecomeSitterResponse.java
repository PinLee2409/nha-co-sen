package com.example.identitypetservice.dto.response.auth;

import com.example.identitypetservice.dto.response.SitterProfilePrivateResponse;

// accessToken mới mang role sau khi đã thành sitter; client phải thay token cũ
public record BecomeSitterResponse(String accessToken, String tokenType, SitterProfilePrivateResponse profile) {
}
