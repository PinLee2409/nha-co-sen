"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import RequireUser from "@/components/auth/RequireUser";
import { button } from "@/components/ui/button";
import { EmptyState, PawLoader } from "@/components/ui/States";
import { listNotifications, markAllRead, markRead } from "@/lib/api/notification";
import { formatDateTime } from "@/lib/booking";

export default function NotificationList() {
  return (
    <RequireUser message="Đăng nhập để xem thông báo nha.">{({ token }) => <Inbox token={token} />}</RequireUser>
  );
}

function Inbox({ token }) {
  const [attempt, setAttempt] = useState(0);
  const [data, setData] = useState(null);
  const key = `${token}:${attempt}`;

  useEffect(() => {
    let ignore = false;
    listNotifications(token)
      .then((list) => !ignore && setData({ key, list }))
      .catch((error) => !ignore && setData({ key, error: error.message }));
    return () => {
      ignore = true;
    };
  }, [token, key]);

  const read = (id) => {
    setData((current) => ({ ...current, list: current.list.map((item) => (item.id === id ? { ...item, read: true } : item)) }));
    markRead(token, id).catch(() => {});
  };
  const readAll = () => {
    setData((current) => ({ ...current, list: current.list.map((item) => ({ ...item, read: true })) }));
    markAllRead(token).catch(() => {});
  };

  if (data?.key !== key) return <PawLoader label="Đang tải thông báo…" />;
  if (data.error) {
    return (
      <EmptyState
        title="Chưa tải được thông báo"
        action={
          <button type="button" onClick={() => setAttempt((value) => value + 1)} className={button("pink")}>
            Thử lại
          </button>
        }
      >
        {data.error}
      </EmptyState>
    );
  }
  if (data.list.length === 0) return <EmptyState title="Chưa có thông báo nào. Khi có đơn mới, bạn sẽ thấy ở đây." />;

  const unread = data.list.some((item) => !item.read);
  return (
    <>
      {unread && (
        <button type="button" onClick={readAll} className={`${button("mint", "sm")} mt-4`}>
          Đánh dấu đã đọc hết
        </button>
      )}
      <ul className="mt-4 space-y-3">
        {data.list.map((item) => (
          <li key={item.id}>
            <Link
              href="/bookings"
              onClick={() => !item.read && read(item.id)}
              className={`block rounded-2xl border-2 border-cocoa p-4 hover:bg-peach ${item.read ? "bg-white" : "bg-lilac"}`}
            >
              <p className="font-extrabold">
                {!item.read && <span className="mr-2 inline-block size-2 rounded-full bg-pink align-middle" aria-label="Chưa đọc" />}
                {item.title}
              </p>
              <p className="mt-1">{item.content}</p>
              <p className="mt-2 text-sm text-cocoa/60">{formatDateTime(item.createdAt)}</p>
            </Link>
          </li>
        ))}
      </ul>
    </>
  );
}
