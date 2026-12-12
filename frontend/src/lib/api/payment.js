// API của payment-service
import { apiFetch } from "./client";

const BASE = "/payment";

// Trả về { paymentUrl }: địa chỉ trang thanh toán của VNPay
export const startPayment = (token, bookingId) => apiFetch(`${BASE}/bookings/${bookingId}/pay`, { method: "POST", token });

// search: chuỗi tham số VNPay gắn vào địa chỉ khi đưa khách quay về, ví dụ "?vnp_Amount=...&vnp_SecureHash=..."
export const confirmVnpayReturn = (search) => apiFetch(`${BASE}/vnpay/return${search}`);

// Số tiền khách được hoàn nếu huỷ đơn này ngay bây giờ (khách và người chăm của đơn đều xem được)
export const getCancelQuote = (token, bookingId) => apiFetch(`${BASE}/bookings/${bookingId}/cancel-quote`, { token });

export const listMyRefunds = (token) => apiFetch(`${BASE}/refunds/mine`, { token });

export const setRefundBankInfo = (token, refundId, bankInfo) =>
  apiFetch(`${BASE}/refunds/${refundId}/bank-info`, { method: "PUT", body: { bankInfo }, token });

// Quản trị: status là PENDING (chờ hoàn) hoặc COMPLETED (đã hoàn)
export const listRefunds = (token, status = "PENDING") => apiFetch(`${BASE}/admin/refunds?status=${status}`, { token });

// Người chăm: tiền công của mình. Trả về { bankInfo, unpaidTotal, paidTotal, items }
export const getMyEarnings = (token) => apiFetch(`${BASE}/earnings/mine`, { token });

export const setPayoutBankInfo = (token, bankInfo) =>
  apiFetch(`${BASE}/earnings/bank-info`, { method: "PUT", body: { bankInfo }, token });

// Quản trị: status là UNPAID (chờ trả) hoặc PAID (đã trả)
export const listPayouts = (token, status = "UNPAID") => apiFetch(`${BASE}/admin/payouts?status=${status}`, { token });

export const payPayout = (token, sitterId, transactionIds, transferRef) =>
  apiFetch(`${BASE}/admin/payouts/${sitterId}/pay`, { method: "POST", body: { transactionIds, transferRef }, token });

export const getAdminPaymentSummary = (token) => apiFetch(`${BASE}/admin/summary`, { token });

export const completeRefund = (token, refundId, transferRef) =>
  apiFetch(`${BASE}/admin/refunds/${refundId}/complete`, { method: "POST", body: { transferRef }, token });
