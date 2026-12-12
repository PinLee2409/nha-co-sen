"use client";

import { useLayoutEffect } from "react";

// Gắn vào <html> để cỡ chữ gốc phóng theo bề rộng màn (xem globals.css), rời khu admin thì gỡ ra.
// Dùng effect chứ không dùng :has() vì Next vẫn giữ trang cũ ẩn trong DOM sau khi chuyển trang.
export default function AdminScale() {
  useLayoutEffect(() => {
    const root = document.documentElement;
    root.classList.add("admin-scale");
    return () => root.classList.remove("admin-scale");
  }, []);
  return null;
}
