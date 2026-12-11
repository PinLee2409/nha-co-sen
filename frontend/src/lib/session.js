"use client";

import { useSyncExternalStore } from "react";

const KEY = "pawmew.token";
const listeners = new Set();
const emit = () => listeners.forEach((listener) => listener());

function subscribe(listener) {
  listeners.add(listener);
  window.addEventListener("storage", listener);
  return () => {
    listeners.delete(listener);
    window.removeEventListener("storage", listener);
  };
}

export function setToken(token) {
  localStorage.setItem(KEY, token);
  emit();
}

export function clearToken() {
  localStorage.removeItem(KEY);
  emit();
}

// undefined: chưa biết (đang dựng ở server), null: chưa đăng nhập
export function useToken() {
  return useSyncExternalStore(subscribe, () => localStorage.getItem(KEY), () => undefined);
}
