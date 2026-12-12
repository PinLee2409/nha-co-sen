package com.example.bookingservice.controller;

import com.example.bookingservice.dto.request.BookingCreationRequest;
import com.example.bookingservice.dto.response.BookingResponse;
import com.example.bookingservice.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Người dùng lấy từ token (subject = userId), không nhận id từ client
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@AuthenticationPrincipal Jwt jwt,
                                  @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
                                  @Valid @RequestBody BookingCreationRequest request) {
        return bookingService.create(jwt.getSubject(), authorization, request);
    }

    // Đơn mình đã đặt
    @GetMapping("/mine")
    public List<BookingResponse> getMine(@AuthenticationPrincipal Jwt jwt) {
        return bookingService.getMine(jwt.getSubject());
    }

    // Đơn khách gửi tới người chăm
    @GetMapping("/jobs")
    public List<BookingResponse> getJobs(@AuthenticationPrincipal Jwt jwt) {
        return bookingService.getJobs(jwt.getSubject());
    }

    @PostMapping("/{id}/accept")
    public BookingResponse accept(@AuthenticationPrincipal Jwt jwt,
                                  @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
                                  @PathVariable String id) {
        return bookingService.accept(jwt.getSubject(), authorization, id);
    }

    @PostMapping("/{id}/reject")
    public BookingResponse reject(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return bookingService.reject(jwt.getSubject(), id);
    }

    @PostMapping("/{id}/start")
    public BookingResponse start(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return bookingService.start(jwt.getSubject(), id);
    }

    @PostMapping("/{id}/complete")
    public BookingResponse complete(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return bookingService.complete(jwt.getSubject(), id);
    }

    // Body không bắt buộc: {"refundBankInfo": "..."} là tài khoản khách muốn nhận tiền hoàn
    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable String id,
                                  @RequestBody(required = false) java.util.Map<String, String> body) {
        return bookingService.cancel(jwt.getSubject(), id, body == null ? null : body.get("refundBankInfo"));
    }
}
