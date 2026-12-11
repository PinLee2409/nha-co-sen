// API của identity-pet-service
import { apiFetch } from "./client";

const BASE = "/identity-pet";

export const register = (payload) => apiFetch(`${BASE}/auth/register`, { method: "POST", body: payload });

export const login = (payload) => apiFetch(`${BASE}/auth/login`, { method: "POST", body: payload });

export const getMe = (token) => apiFetch(`${BASE}/me`, { token });

export const updateMe = (token, payload) => apiFetch(`${BASE}/me`, { method: "PUT", body: payload, token });
