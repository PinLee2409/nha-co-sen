package com.example.bookingservice.dto.request;

import com.example.bookingservice.enums.CareActivityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CareLogRequest(
        @NotNull(message = "Chọn loại cập nhật") CareActivityType activityType,
        @NotBlank(message = "Viết vài chữ về bé nha") @Size(max = 500, message = "Tối đa 500 ký tự") String description) {
}
