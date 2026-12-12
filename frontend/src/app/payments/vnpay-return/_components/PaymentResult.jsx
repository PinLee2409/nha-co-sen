"use client";

import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { useEffect, useState } from "react";
import { button } from "@/components/ui/button";
import { EmptyState, PawLoader } from "@/components/ui/States";
import { confirmVnpayReturn } from "@/lib/api/payment";

export default function PaymentResult() {
  const search = useSearchParams().toString();
  const [data, setData] = useState(null);
  const [attempt, setAttempt] = useState(0);
  const key = `${search}:${attempt}`;

  useEffect(() => {
    let ignore = false;
    confirmVnpayReturn(`?${search}`)
      .then((result) => !ignore && setData({ key, result }))
      .catch((error) => !ignore && setData({ key, error: error.message }));
    return () => {
      ignore = true;
    };
  }, [search, key]);

  if (!search) {
    return <EmptyState title="Chưa có kết quả thanh toán nào để xem" action={<BookingsLink />} />;
  }
  if (data?.key !== key) return <PawLoader label="Đang kiểm tra thanh toán…" />;
  if (data.error) {
    return (
      <EmptyState
        title="Chưa kiểm tra được thanh toán"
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

  const { result } = data;
  const ok = result.status === "SUCCESS";
  return (
    <section className={`${ok ? "bg-mint" : "bg-peach"} mt-8 rounded-[28px] border-2 border-cocoa p-6 shadow-soft`}>
      <h2 className="text-2xl font-extrabold">{ok ? "Đã thanh toán" : "Chưa thanh toán xong"}</h2>
      <p className="mt-1 font-bold">Đơn {result.bookingCode}</p>
      <p className="mt-3 text-lg" role="status">
        {result.message}
      </p>
      <div className="mt-5">
        <BookingsLink />
      </div>
    </section>
  );
}

function BookingsLink() {
  return (
    <Link href="/bookings" className={button("pink")}>
      Về Lịch của tôi
    </Link>
  );
}
