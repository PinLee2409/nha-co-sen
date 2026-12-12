package com.example.paymentservice.dto;

import java.util.List;

/** bankInfo null nếu người chăm chưa nhập tài khoản nhận tiền. */
public record Earnings(String bankInfo, long unpaidTotal, long paidTotal, List<EarningItem> items) {
}
