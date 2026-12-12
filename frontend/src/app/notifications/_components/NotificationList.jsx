"use client";

import Link from "next/link";
import { useCallback } from "react";
import RequireUser from "@/components/auth/RequireUser";
import { button } from "@/components/ui/button";
import { EmptyState, LoadError, PawLoader } from "@/components/ui/States";
import { listNotifications, markAllRead, markRead } from "@/lib/api/notification";
import { formatDateTime } from "@/lib/booking";
import { useLoad } from "@/lib/useLoad";

export default function NotificationList() {
  return (
    <RequireUser message="Đăng nhập để xem thông báo nha.">{({ token }) => <Inbox token={token} />}</RequireUser>
  );
}

function Inbox({ token }) {
  const load = useCallback(() => listNotifications(token), [token]);
  const { loading, data: list, error, reload, setData } = useLoad(load);

  const read = (id) => {
    setData((items) => items.map((item) => (item.id === id ? { ...item, read: true } : item)));
    markRead(token, id).catch(() => {});
  };
  const readAll = () => {
    setData((items) => items.map((item) => ({ ...item, read: true })));
    markAllRead(token).catch(() => {});
  };

  if (loading) return <PawLoader label="Đang tải thông báo…" />;
  if (error) return <LoadError title="Chưa tải được thông báo" message={error.message} onRetry={reload} />;
  if (list.length === 0) return <EmptyState title="Chưa có thông báo nào. Khi có đơn mới, bạn sẽ thấy ở đây." />;

  const unread = list.some((item) => !item.read);
  return (
    <>
      {unread && (
        <button type="button" onClick={readAll} className={`${button("mint", "sm")} mt-4`}>
          Đánh dấu đã đọc hết
        </button>
      )}
      <ul className="mt-4 space-y-3">
        {list.map((item) => (
          <li key={item.id}>
            <Link
              // Thông báo tiền công mở trang người chăm, còn lại là chuyện của đơn đặt lịch
              href={item.referenceType === "PAYMENT" ? "/me/sitter/earnings" : "/bookings"}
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
