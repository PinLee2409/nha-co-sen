package com.example.bookingservice.dto.response;

import com.example.bookingservice.enums.BookingStatus;
import com.example.bookingservice.enums.CancelBy;
import com.example.bookingservice.enums.ServiceLocation;
import com.example.bookingservice.enums.ServiceType;
import com.example.bookingservice.enums.VaccinationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

// Số điện thoại và địa chỉ của bên kia là null cho tới khi người chăm nhận lịch
public record BookingResponse(
        String id,
        String bookingCode,
        BookingStatus status,
        CancelBy cancelledBy,
        String customerName,
        String customerPhone,
        String sitterId,
        String sitterName,
        String sitterPhone,
        Instant serviceStartAt,
        Instant serviceEndAt,
        Long totalAmount,
        String customerNote,
        Instant sitterResponseDeadline,
        // Mốc sớm nhất người chăm được bấm "Bắt đầu chăm" / "Hoàn thành"; null khi đơn không ở bước đó
        Instant startFrom,
        Instant completeFrom,
        List<Detail> details) {

    public record Detail(
            ServiceType serviceType,
            ServiceLocation serviceLocation,
            String serviceAddress,
            String serviceDistrict,
            String serviceProvince,
            String addressNote,
            Integer units,
            Long subtotalAmount,
            List<Pet> pets) {
    }

    public record Pet(
            String name,
            String species,
            String breed,
            BigDecimal weightKg,
            VaccinationStatus vaccinationStatus,
            String medicalNotes,
            String specialCareInstruction,
            Long lineAmount) {
    }
}
