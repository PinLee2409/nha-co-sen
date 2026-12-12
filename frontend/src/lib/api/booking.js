// API của booking-service
import { apiFetch } from "./client";

const BASE = "/bookings";

export const createBooking = (token, payload) => apiFetch(BASE, { method: "POST", body: payload, token });

export const listMyBookings = (token) => apiFetch(`${BASE}/mine`, { token });

export const listJobs = (token) => apiFetch(`${BASE}/jobs`, { token });

// action: accept, reject, cancel, start, complete
// body không bắt buộc, ví dụ { refundBankInfo } khi khách huỷ đơn đã thanh toán
// Quản trị: view là ATTENTION (cần xử lý), OPEN (đang mở) hoặc CLOSED (đã đóng)
export const listAdminBookings = (token, view) => apiFetch(`${BASE}/admin?view=${view}`, { token });

export const getAdminBookingSummary = (token) => apiFetch(`${BASE}/admin/summary`, { token });

// action: cancel (kèm { reason }) hoặc complete
export const actAsAdmin = (token, id, action, body) =>
  apiFetch(`${BASE}/admin/${id}/${action}`, { method: "POST", body, token });

export const actOnBooking = (token, id, action, body) => apiFetch(`${BASE}/${id}/${action}`, { method: "POST", body, token });

// Nhật ký chăm bé của một đơn
export const listCareLogs = (token, id) => apiFetch(`${BASE}/${id}/care-logs`, { token });

export const addCareLog = (token, id, payload) => apiFetch(`${BASE}/${id}/care-logs`, { method: "POST", body: payload, token });

export const listAdminCareLogs = (token, id) => apiFetch(`${BASE}/admin/${id}/care-logs`, { token });

// Đánh giá: nằm cùng booking-service nhưng ở đường /reviews
export const listAdminReviews = (token, hidden) => apiFetch(`/reviews/admin?hidden=${hidden}`, { token });

// action: hide (kèm { reason }) hoặc unhide
export const actOnReview = (token, id, action, body) =>
  apiFetch(`/reviews/admin/${id}/${action}`, { method: "POST", body, token });

export const listMyReviews = (token) => apiFetch("/reviews/mine", { token });

export const listSitterReviews = (sitterId) => apiFetch(`/reviews/sitters/${sitterId}`);

export const createReview = (token, bookingId, payload) =>
  apiFetch(`/reviews/bookings/${bookingId}`, { method: "POST", body: payload, token });

export const replyReview = (token, bookingId, reply) =>
  apiFetch(`/reviews/bookings/${bookingId}/reply`, { method: "POST", body: { reply }, token });
