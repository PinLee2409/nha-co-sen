package com.example.bookingservice.client;

import com.example.bookingservice.dto.response.RatingTotal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

// Ghi điểm sang hồ sơ người chăm (đường nội bộ, không đi qua gateway)
@FeignClient(name = "identity-pet-service", contextId = "identityRating", url = "${identity.url:}")
public interface IdentityRatingClient {

    @PutMapping("/internal/sitters/{id}/rating")
    void update(@PathVariable("id") String sitterId,
                @RequestHeader("X-Internal-Key") String key,
                @RequestBody RatingTotal total);
}
