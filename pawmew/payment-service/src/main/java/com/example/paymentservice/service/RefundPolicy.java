package com.example.paymentservice.service;

import com.example.paymentservice.enums.SettlementType;

import java.time.Instant;

/**
 * Chính sách chia tiền đơn đã thanh toán. Mọi con số nằm ở đây để đổi một chỗ.
 *
 * Chăm xong:  nền tảng 10%, người chăm 90%.
 * Khách huỷ: trước hạn huỷ miễn phí (24 giờ trước giờ bắt đầu) được hoàn 100%.
 *            Sau hạn đó: người chăm 40%, nền tảng 10%, khách được hoàn phần còn lại (50%).
 * Người chăm huỷ: khách luôn được hoàn 100%. Huỷ sau hạn thì ghi nhận một khoản phạt (chưa trừ tiền thật).
 * Quản trị viên huỷ: khách được hoàn 100%, không ai bị tính phạt.
 *
 * Ba phần refund + sitterEarning + platformFee luôn cộng đúng bằng số tiền khách đã trả.
 */
public final class RefundPolicy {

    public static final int PLATFORM_FEE_PERCENT = 10;
    public static final int SITTER_SHARE_WHEN_LATE_PERCENT = 40;
    public static final int SITTER_PENALTY_PERCENT = 10;

    public enum Actor {
        CUSTOMER, SITTER, ADMIN
    }

    public record Settlement(SettlementType type, long refund, long sitterEarning, long platformFee,
                             long sitterPenalty, boolean late) {
    }

    private RefundPolicy() {
    }

    /** Chăm xong: nền tảng giữ phí, còn lại là tiền công người chăm. */
    public static Settlement onComplete(long amount) {
        long fee = amount * PLATFORM_FEE_PERCENT / 100;
        return new Settlement(SettlementType.COMPLETED, 0, amount - fee, fee, 0, false);
    }

    public static Settlement onCancel(long amount, Actor by, Instant freeCancelUntil, Instant now) {
        boolean late = freeCancelUntil != null && now.isAfter(freeCancelUntil);
        SettlementType type = late ? SettlementType.CANCEL_LATE : SettlementType.CANCEL_FREE;
        if (by == Actor.ADMIN) {
            return new Settlement(SettlementType.CANCEL_FREE, amount, 0, 0, 0, false);
        }
        if (by == Actor.SITTER) {
            return new Settlement(type, amount, 0, 0, late ? amount * SITTER_PENALTY_PERCENT / 100 : 0, late);
        }
        if (!late) {
            return new Settlement(type, amount, 0, 0, 0, false);
        }
        long fee = amount * PLATFORM_FEE_PERCENT / 100;
        long sitter = amount * SITTER_SHARE_WHEN_LATE_PERCENT / 100;
        return new Settlement(type, amount - fee - sitter, sitter, fee, 0, true);
    }
}
