"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import RequireUser from "@/components/auth/RequireUser";
import { button } from "@/components/ui/button";
import { EmptyState, PawLoader } from "@/components/ui/States";
import { listJobs, listMyBookings } from "@/lib/api/booking";
import BookingCard from "./BookingCard";

export default function BookingsView() {
  return (
    <RequireUser message="Đăng nhập để xem lịch đặt của bạn nha.">
      {({ user, token }) => (
        <>
          {user.role === "PET_SITTER" && (
            <Section title="Khách đặt bạn" token={token} load={listJobs} forSitter empty="Chưa có ai đặt lịch. Có đơn mới sẽ hiện ở đây." />
          )}
          <Section
            title="Bạn đã đặt"
            token={token}
            load={listMyBookings}
            empty="Bạn chưa đặt lịch nào."
            action={
              <Link href="/sitters" className={button("pink")}>
                Tìm người chăm
              </Link>
            }
          />
        </>
      )}
    </RequireUser>
  );
}

function Section({ title, token, load, forSitter = false, empty, action }) {
  const [attempt, setAttempt] = useState(0);
  const [data, setData] = useState(null);
  const key = `${token}:${attempt}`;

  useEffect(() => {
    let ignore = false;
    load(token)
      .then((list) => !ignore && setData({ key, list }))
      .catch((error) => !ignore && setData({ key, error: error.message }));
    return () => {
      ignore = true;
    };
  }, [token, key, load]);

  const reload = () => setAttempt((value) => value + 1);
  const replace = (booking) => setData((current) => ({ ...current, list: current.list.map((item) => (item.id === booking.id ? booking : item)) }));

  let body;
  if (data?.key !== key) body = <PawLoader label="Đang tải lịch…" />;
  else if (data.error) {
    body = (
      <EmptyState
        title="Chưa tải được lịch"
        action={
          <button type="button" onClick={reload} className={button("pink")}>
            Thử lại
          </button>
        }
      >
        {data.error}
      </EmptyState>
    );
  } else if (data.list.length === 0) {
    body = (
      <EmptyState title={empty} action={action} />
    );
  } else {
    body = (
      <ul className="mt-4 space-y-4">
        {data.list.map((booking) => (
          <li key={booking.id}>
            <BookingCard booking={booking} token={token} forSitter={forSitter} onChange={replace} />
          </li>
        ))}
      </ul>
    );
  }

  return (
    <section className="mt-8">
      <h2 className="text-2xl font-extrabold">{title}</h2>
      {body}
    </section>
  );
}
