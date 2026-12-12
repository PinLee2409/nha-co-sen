package com.example.paymentservice.dto;

/** Một hàng đợi việc: bao nhiêu mục, tổng bao nhiêu tiền. */
public record Tally(long count, long amount) {
}
