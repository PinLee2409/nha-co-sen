package com.example.bookingservice.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull(message = "Chọn số sao nha")
        @Min(value = 1, message = "Thấp nhất là 1 sao")
        @Max(value = 5, message = "Cao nhất là 5 sao")
        Integer rating,
        @Size(max = 1000, message = "Nhận xét tối đa 1000 ký tự")
        String comment) {
}
