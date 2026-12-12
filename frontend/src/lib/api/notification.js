// API của notification-service
import { apiFetch } from "./client";

const BASE = "/notification";

export const listNotifications = (token) => apiFetch(BASE, { token });

export const unreadCount = (token) => apiFetch(`${BASE}/unread-count`, { token });

export const markRead = (token, id) => apiFetch(`${BASE}/${id}/read`, { method: "POST", token });

export const markAllRead = (token) => apiFetch(`${BASE}/read-all`, { method: "POST", token });
