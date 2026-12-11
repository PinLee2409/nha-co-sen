package com.example.bookingservice.client;

import com.example.bookingservice.enums.ServiceType;
import com.example.bookingservice.enums.VaccinationStatus;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.math.BigDecimal;
import java.util.List;

// Hỏi identity-pet-service bằng token của người đang gọi, nên chỉ đọc được đúng dữ liệu họ được xem.
// identity.url để trống thì tìm service qua Eureka.
@FeignClient(name = "identity-pet-service", url = "${identity.url:}", path = "/api/identity-pet")
public interface IdentityPetClient {

    @GetMapping("/me")
    Account me(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization);

    @GetMapping("/me/pets")
    List<Pet> myPets(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization);

    @GetMapping("/sitters/me")
    MySitter mySitter(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization);

    // Chỉ trả về người chăm đã duyệt, đang nhận lịch
    @GetMapping("/sitters/{id}")
    Sitter sitter(@PathVariable("id") String id);

    record Account(String id, String fullName, String phone) {
    }

    record Pet(String id, String animalCategoryId, String animalCategoryName, String name, String breed,
               BigDecimal weightKg, VaccinationStatus vaccinationStatus, String medicalNotes) {
    }

    record MySitter(String addressDetail, String district, String province) {
    }

    record Sitter(String id, String fullName, String district, String province, List<Offer> services) {
    }

    record Offer(String id, ServiceType serviceType, String animalCategoryId, Long basePrice,
                 Integer durationMinutes, BigDecimal maxPetWeightKg) {
    }
}
