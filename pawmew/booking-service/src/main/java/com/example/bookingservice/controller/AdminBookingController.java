package com.example.bookingservice.controller;

import com.example.bookingservice.dto.response.AdminBooking;
import com.example.bookingservice.dto.response.BookingSummary;
import com.example.bookingservice.service.AdminBookingService;
import com.example.bookingservice.service.AdminBookingService.View;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Chỉ ADMIN vào được (SecurityConfig)
@RestController
@RequestMapping("/api/bookings/admin")
@RequiredArgsConstructor
public class AdminBookingController {

    private final AdminBookingService service;

    @GetMapping
    public List<AdminBooking> list(@RequestParam(defaultValue = "ATTENTION") View view) {
        return service.list(view);
    }

    @GetMapping("/summary")
    public BookingSummary summary() {
        return service.summary();
    }

    @PostMapping("/{id}/cancel")
    public AdminBooking cancel(@PathVariable String id, @RequestBody Map<String, String> body) {
        return service.cancel(id, body.get("reason"));
    }

    @PostMapping("/{id}/complete")
    public AdminBooking complete(@PathVariable String id) {
        return service.complete(id);
    }
}
