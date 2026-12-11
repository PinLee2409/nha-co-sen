"use client";

import { useSyncExternalStore } from "react";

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

function createSession(key) {
  return {
    setToken(token) {
      localStorage.setItem(key, token);
      emit();
    },
    clearToken() {
      localStorage.removeItem(key);
      emit();
    },
    // Đọc thẳng localStorage, dùng trong effect khi giá trị đang render có thể đã cũ
    hasToken: () => localStorage.getItem(key) !== null,
    // undefined: chưa biết (đang dựng ở server), null: chưa đăng nhập
    useToken() {
      return useSyncExternalStore(subscribe, () => localStorage.getItem(key), () => undefined);
    },
  };
}

// Hai phiên tách nhau: đăng nhập quản trị không đụng tới tài khoản đang dùng ngoài trang chủ
export const userSession = createSession("pawmew.token");
export const adminSession = createSession("pawmew.admin.token");

export const { setToken, clearToken, useToken } = userSession;
