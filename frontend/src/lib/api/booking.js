// API của booking-service
import { apiFetch } from "./client";

const BASE = "/bookings";

export const createBooking = (token, payload) => apiFetch(BASE, { method: "POST", body: payload, token });

export const listMyBookings = (token) => apiFetch(`${BASE}/mine`, { token });

export const listJobs = (token) => apiFetch(`${BASE}/jobs`, { token });

// action: accept, reject, cancel, start, complete
// body không bắt buộc, ví dụ { refundBankInfo } khi khách huỷ đơn đã thanh toán
export const actOnBooking = (token, id, action, body) => apiFetch(`${BASE}/${id}/${action}`, { method: "POST", body, token });
