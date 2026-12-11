package com.example.bookingservice.dto.request;

import com.example.bookingservice.enums.ServiceType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

// Tên, số điện thoại và giá do server lấy từ hồ sơ, không nhận từ client
public record BookingCreationRequest(@NotBlank String sitterId,
                                     @Size(max = 1000) String customerNote,
                                     @NotEmpty @Size(max = 4) List<@Valid BookingDetailRequest> details) {

    public record BookingDetailRequest(@NotNull ServiceType serviceType,
                                       // Địa chỉ chỉ cần khi người chăm đến nhà (dắt đi dạo, ghé nhà)
                                       @Size(max = 300) String serviceAddress,
                                       @Size(max = 100) String serviceDistrict,
                                       @Size(max = 100) String serviceProvince,
                                       @Size(max = 300) String addressNote,
                                       @NotNull Instant serviceStartAt,
                                       // Chỉ gửi lưu trú cần; dịch vụ khác tính theo số phút của người chăm
                                       Instant serviceEndAt,
                                       @NotEmpty @Size(max = 10) List<@Valid BookingPetRequest> pets) {
    }

    public record BookingPetRequest(@NotBlank String petId,
                                    @Size(max = 500) String specialCareInstruction) {
    }
}
