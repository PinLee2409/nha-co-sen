package com.example.bookingservice.service;

import com.example.bookingservice.model.Booking;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

// Khi nào người chăm được bấm "Bắt đầu chăm" và "Hoàn thành". Mọi con số nằm ở đây để đổi một chỗ.
public final class CarePolicy {

    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    // Khách có thể mang bé tới sớm một chút
    private static final Duration START_EARLY = Duration.ofMinutes(30);
    // Người chăm quên bấm Hoàn thành thì chừng này sau giờ kết thúc hệ thống tự đóng đơn
    public static final Duration AUTO_COMPLETE_AFTER = Duration.ofHours(24);

    private CarePolicy() {
    }

    public static Instant startFrom(Booking booking) {
        return booking.getServiceStartAt().minus(START_EARLY);
    }

    // Từ đầu ngày kết thúc (khách đón bé sớm trong ngày cuối vẫn bấm được), nhưng không trước giờ bắt đầu
    public static Instant completeFrom(Booking booking) {
        Instant lastDay = LocalDate.ofInstant(booking.getServiceEndAt(), ZONE).atStartOfDay(ZONE).toInstant();
        return lastDay.isAfter(booking.getServiceStartAt()) ? lastDay : booking.getServiceStartAt();
    }
}
