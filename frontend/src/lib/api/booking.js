// API của booking-service
import { apiFetch } from "./client";

const BASE = "/bookings";

export const createBooking = (token, payload) => apiFetch(BASE, { method: "POST", body: payload, token });

export const listMyBookings = (token) => apiFetch(`${BASE}/mine`, { token });

export const listJobs = (token) => apiFetch(`${BASE}/jobs`, { token });

// action: accept, reject, cancel
export const actOnBooking = (token, id, action) => apiFetch(`${BASE}/${id}/${action}`, { method: "POST", token });
