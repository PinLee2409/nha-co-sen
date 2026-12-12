"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import Icon from "@/components/ui/Icon";
import { unreadCount } from "@/lib/api/notification";

const REFRESH_MS = 60_000;

// Chuông trên đầu trang: số thông báo chưa đọc, tự cập nhật mỗi phút
export default function NotificationBell({ token }) {
  const [count, setCount] = useState(0);

  useEffect(() => {
    let ignore = false;
    const load = () =>
      unreadCount(token)
        .then((data) => !ignore && setCount(data.count))
        .catch(() => {});
    load();
    const timer = setInterval(load, REFRESH_MS);
    return () => {
      ignore = true;
      clearInterval(timer);
    };
  }, [token]);

  return (
    <Link
      href="/notifications"
      aria-label={count > 0 ? `Thông báo, ${count} chưa đọc` : "Thông báo"}
      title="Thông báo"
      className="relative hidden size-10 place-items-center rounded-full hover:bg-peach sm:grid"
    >
      <Icon name="bell" />
      {count > 0 && (
        <span className="absolute top-0.5 right-0.5 grid min-w-5 place-items-center rounded-full bg-pink px-1 text-xs font-extrabold text-cocoa ring-2 ring-cream">
          {count > 9 ? "9+" : count}
        </span>
      )}
    </Link>
  );
}
