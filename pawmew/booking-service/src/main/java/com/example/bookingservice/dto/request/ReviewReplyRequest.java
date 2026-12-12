package com.example.bookingservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReviewReplyRequest(
        @NotBlank(message = "Nhập nội dung trả lời nha")
        @Size(max = 1000, message = "Trả lời tối đa 1000 ký tự")
        String reply) {
}
