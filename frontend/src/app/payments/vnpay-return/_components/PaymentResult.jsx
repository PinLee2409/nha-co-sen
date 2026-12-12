"use client";

import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { useCallback } from "react";
import { button } from "@/components/ui/button";
import { EmptyState, LoadError, PawLoader } from "@/components/ui/States";
import { confirmVnpayReturn } from "@/lib/api/payment";
import { useLoad } from "@/lib/useLoad";

export default function PaymentResult() {
  const search = useSearchParams().toString();
  const load = useCallback(() => confirmVnpayReturn(`?${search}`), [search]);
  const { loading, data: result, error, reload } = useLoad(load);

  if (!search) {
    return <EmptyState title="Chưa có kết quả thanh toán nào để xem" action={<BookingsLink />} />;
  }
  if (loading) return <PawLoader label="Đang kiểm tra thanh toán…" />;
  if (error) return <LoadError title="Chưa kiểm tra được thanh toán" message={error.message} onRetry={reload} />;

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
