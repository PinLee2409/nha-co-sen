// API của identity-pet-service
import { apiFetch } from "./client";

const BASE = "/identity-pet";

export const register = (payload) => apiFetch(`${BASE}/auth/register`, { method: "POST", body: payload });

export const login = (payload) => apiFetch(`${BASE}/auth/login`, { method: "POST", body: payload });

export const adminLogin = (payload) => apiFetch(`${BASE}/auth/admin/login`, { method: "POST", body: payload });

export const getPrices = () => apiFetch(`${BASE}/prices`);

export const listSitters = () => apiFetch(`${BASE}/sitters`);

export const getSitter = (id) => apiFetch(`${BASE}/sitters/${encodeURIComponent(id)}`);

export const getMe = (token) => apiFetch(`${BASE}/me`, { token });

export const updateMe = (token, payload) => apiFetch(`${BASE}/me`, { method: "PUT", body: payload, token });

export const getAnimalCategories = () => apiFetch(`${BASE}/animal-categories`);

export const listPets = (token) => apiFetch(`${BASE}/me/pets`, { token });

export const createPet = (token, payload) => apiFetch(`${BASE}/me/pets`, { method: "POST", body: payload, token });

export const updatePet = (token, id, payload) => apiFetch(`${BASE}/me/pets/${id}`, { method: "PUT", body: payload, token });

export const deletePet = (token, id) => apiFetch(`${BASE}/me/pets/${id}`, { method: "DELETE", token });

export const getMySitter = (token) => apiFetch(`${BASE}/sitters/me`, { token });

export const registerSitter = (token, payload) => apiFetch(`${BASE}/sitters/me`, { method: "POST", body: payload, token });

export const updateMySitter = (token, payload) => apiFetch(`${BASE}/sitters/me`, { method: "PUT", body: payload, token });

export const listSitterApplications = (token) => apiFetch(`${BASE}/admin/sitters`, { token });

export const approveSitter = (token, userId) => apiFetch(`${BASE}/admin/sitters/${userId}/approve`, { method: "POST", token });

export const rejectSitter = (token, userId, reason) =>
  apiFetch(`${BASE}/admin/sitters/${userId}/reject`, { method: "POST", body: { reason }, token });

export const listMyServices = (token) => apiFetch(`${BASE}/sitters/me/services`, { token });

export const createMyService = (token, payload) => apiFetch(`${BASE}/sitters/me/services`, { method: "POST", body: payload, token });

export const updateMyService = (token, id, payload) =>
  apiFetch(`${BASE}/sitters/me/services/${id}`, { method: "PUT", body: payload, token });

export const deleteMyService = (token, id) => apiFetch(`${BASE}/sitters/me/services/${id}`, { method: "DELETE", token });
