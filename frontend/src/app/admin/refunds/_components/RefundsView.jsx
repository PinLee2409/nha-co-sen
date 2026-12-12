"use client";

import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import RequireUser from "@/components/auth/RequireUser";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import { EmptyState, PawLoader } from "@/components/ui/States";
import { completeRefund, listRefunds } from "@/lib/api/payment";
import { formatDateTime } from "@/lib/booking";
import { adminSession } from "@/lib/session";
import { formatMoney } from "@/lib/sitter";

const TABS = { PENDING: "Chờ hoàn", COMPLETED: "Đã hoàn" };
const REASON = { CANCELLATION: "Huỷ đơn", DUPLICATE: "Thanh toán trùng", ORPHANED: "Đơn đã đóng" };

function ToAdminLogin() {
  const router = useRouter();
  useEffect(() => {
    if (!adminSession.hasToken()) router.replace("/admin/login");
  }, [router]);
  return <PawLoader label="Đang chuyển tới trang đăng nhập…" />;
}

function RefundCard({ refund, token, onDone }) {
  const [reference, setReference] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const done = refund.status === "COMPLETED";

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      onDone(await completeRefund(token, refund.id, reference));
    } catch (failure) {
      setError(failure.message);
      setBusy(false);
    }
  }

  return (
    <article className="rounded-[28px] border-2 border-cocoa/15 bg-white p-5 shadow-soft">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <span className="rounded-full border-2 border-cocoa bg-peach px-3 py-0.5 text-sm font-extrabold">{REASON[refund.reason]}</span>
        <span className="text-sm font-bold text-cocoa/65">Đơn {refund.bookingCode}</span>
      </div>
      <p className="mt-3 text-3xl font-extrabold">{formatMoney(refund.amount)}</p>
      <p className="text-sm text-cocoa/65">Yêu cầu lúc {formatDateTime(refund.requestedAt)}</p>
      <p className="mt-3 font-bold break-words">
        {refund.refundBankInfo ? `Chuyển tới: ${refund.refundBankInfo}` : "Khách chưa nhập tài khoản nhận tiền, chưa chuyển được."}
      </p>
      {done ? (
        <p className="mt-3 rounded-2xl bg-mint px-4 py-3 text-sm font-bold">
          Đã chuyển lúc {formatDateTime(refund.completedAt)}. Mã chuyển khoản: {refund.transferRef}
        </p>
      ) : (
        <form onSubmit={submit} className="mt-4 flex flex-wrap items-end gap-3">
          <label className="block min-w-56 flex-1">
            <span className="mb-1 block pl-1 text-sm font-extrabold">Mã chuyển khoản</span>
            <input
              value={reference}
              onChange={(event) => setReference(event.target.value)}
              disabled={busy || !refund.refundBankInfo}
              maxLength={100}
              autoComplete="off"
              className="h-11 w-full rounded-2xl border-2 border-cocoa/20 bg-white px-4 font-bold outline-none focus:border-cocoa disabled:bg-cocoa/5"
            />
          </label>
          <button type="submit" disabled={busy || !refund.refundBankInfo} className={button("mint", "sm")}>
            {busy ? "Đang lưu…" : "Đã chuyển khoản"}
          </button>
        </form>
      )}
      <div className="mt-3 empty:hidden">
        <FormError message={error} />
      </div>
    </article>
  );
}

function Dashboard({ token }) {
  const [tab, setTab] = useState("PENDING");
  const [attempt, setAttempt] = useState(0);
  const [data, setData] = useState(null);
  const key = `${tab}:${attempt}`;

  useEffect(() => {
    let ignore = false;
    listRefunds(token, tab)
      .then((items) => !ignore && setData({ key, items }))
      .catch((failure) => !ignore && setData({ key, error: failure.message }));
    return () => {
      ignore = true;
    };
  }, [token, tab, key]);

  const reload = () => setAttempt((value) => value + 1);

  let body;
  if (data?.key !== key) body = <PawLoader label="Đang tải khoản hoàn…" />;
  else if (data.error) {
    body = (
      <EmptyState
        title="Chưa tải được khoản hoàn"
        action={
          <button type="button" onClick={reload} className={button("pink")}>
            Thử lại
          </button>
        }
      >
        {data.error}
      </EmptyState>
    );
  } else if (data.items.length === 0) {
    body = <EmptyState title={tab === "PENDING" ? "Không có khoản nào đang chờ hoàn" : "Chưa hoàn khoản nào"} />;
  } else {
    body = (
      <ul className="mt-5 space-y-5">
        {data.items.map((refund) => (
          <li key={refund.id}>
            {/* Hoàn xong thì khoản này chuyển sang tab "Đã hoàn", nên bỏ khỏi danh sách đang xem */}
            <RefundCard refund={refund} token={token} onDone={() => setData((current) => ({ ...current, items: current.items.filter((item) => item.id !== refund.id) }))} />
          </li>
        ))}
      </ul>
    );
  }

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-4xl font-extrabold">Hoàn tiền</h1>
        <button type="button" onClick={reload} className={button("white", "sm")}>
          Tải lại
        </button>
      </div>
      <div className="mt-6 flex gap-3">
        {Object.entries(TABS).map(([status, label]) => (
          <button
            key={status}
            type="button"
            onClick={() => setTab(status)}
            aria-pressed={tab === status}
            className={`cursor-pointer rounded-full border-2 px-5 py-2 font-extrabold ${tab === status ? "border-cocoa bg-lilac shadow-pop" : "border-cocoa/15 bg-white"}`}
          >
            {label}
          </button>
        ))}
      </div>
      {body}
    </>
  );
}

export default function RefundsView() {
  return (
    <RequireUser session={adminSession} signedOut={<ToAdminLogin />}>
      {({ user, token }) =>
        user.role === "ADMIN" ? (
          <Dashboard key={token} token={token} />
        ) : (
          <EmptyState title="Tài khoản này không có quyền quản trị">Đăng nhập bằng tài khoản quản trị để tiếp tục.</EmptyState>
        )
      }
    </RequireUser>
  );
}
