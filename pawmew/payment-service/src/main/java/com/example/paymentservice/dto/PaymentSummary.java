package com.example.paymentservice.dto;

/** refunds: khoản chờ hoàn cho khách. payouts: số người chăm đang chờ trả tiền công. */
public record PaymentSummary(MoneyTotals thisMonth, MoneyTotals allTime, Tally refunds, Tally payouts) {
}
