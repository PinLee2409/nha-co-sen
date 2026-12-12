"use client";

import { useCallback, useState } from "react";
import RequireUser from "@/components/auth/RequireUser";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import { EmptyState, LoadError, PawLoader } from "@/components/ui/States";
import { listSitterApplications } from "@/lib/api/identity";
import { listPayouts, payPayout } from "@/lib/api/payment";
import { EARNING_REASON, formatDateTime } from "@/lib/booking";
import { adminSession } from "@/lib/session";
import { formatMoney } from "@/lib/sitter";
import { useLoad } from "@/lib/useLoad";
import ToAdminLogin from "../../_components/ToAdminLogin";

const TABS = { UNPAID: "Chờ trả", PAID: "Đã trả" };

function PayoutCard({ payout, sitter, token, onDone }) {
  const [reference, setReference] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const done = Boolean(payout.paidAt);

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      // Chỉ trả đúng những đơn đang hiện trên thẻ: đơn mới phát sinh sẽ nằm ở lần tải sau
      await payPayout(token, payout.sitterId, payout.items.map((item) => item.id), reference);
      onDone();
    } catch (failure) {
      setError(failure.message);
      setBusy(false);
    }
  }

  return (
    <article className="rounded-[28px] border-2 border-cocoa/15 bg-white p-5 shadow-soft">
      <p className="font-extrabold break-words">{sitter?.fullName ?? "Người chăm"}</p>
      {sitter?.phone && <p className="text-sm text-cocoa/65">{sitter.phone}</p>}
      <p className="mt-2 text-3xl font-extrabold">{formatMoney(payout.total)}</p>
      <ul className="mt-2 divide-y divide-cocoa/10 text-sm">
        {payout.items.map((item) => (
          <li key={item.id} className="flex flex-wrap justify-between gap-2 py-1.5">
            <span>
              Đơn {item.bookingCode} · {EARNING_REASON[item.type]}
            </span>
            <span className="font-bold">{formatMoney(item.amount)}</span>
          </li>
        ))}
      </ul>
      <p className="mt-3 font-bold break-words">
        {payout.bankInfo ? `Chuyển tới: ${payout.bankInfo}` : "Người chăm chưa nhập tài khoản nhận tiền, chưa chuyển được."}
      </p>
      {done ? (
        <p className="mt-3 rounded-2xl bg-mint px-4 py-3 text-sm font-bold">
          Đã chuyển lúc {formatDateTime(payout.paidAt)}. Mã chuyển khoản: {payout.transferRef}
        </p>
      ) : (
        <form onSubmit={submit} className="mt-4 flex flex-wrap items-end gap-3">
          <label className="block min-w-56 flex-1">
            <span className="mb-1 block pl-1 text-sm font-extrabold">Mã chuyển khoản</span>
            <input
              value={reference}
              onChange={(event) => setReference(event.target.value)}
              disabled={busy || !payout.bankInfo}
              required
              maxLength={100}
              autoComplete="off"
              className="h-11 w-full rounded-2xl border-2 border-cocoa/20 bg-white px-4 font-bold outline-none focus:border-cocoa disabled:bg-cocoa/5"
            />
          </label>
          <button type="submit" disabled={busy || !payout.bankInfo} className={button("mint", "sm")}>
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

// Payment chỉ biết id người chăm; tên và số điện thoại lấy từ identity. Lấy không được thì vẫn trả tiền được.
async function loadPayouts(token, status) {
  const [payouts, sitters] = await Promise.all([
    listPayouts(token, status),
    listSitterApplications(token).catch(() => []),
  ]);
  const byId = new Map(sitters.map((sitter) => [sitter.userId, sitter]));
  return payouts.map((payout) => ({ ...payout, sitter: byId.get(payout.sitterId) }));
}

const keyOf = (payout) => `${payout.sitterId}:${payout.paidAt ?? ""}:${payout.transferRef ?? ""}`;

function Dashboard({ token }) {
  const [tab, setTab] = useState("UNPAID");
  const load = useCallback(() => loadPayouts(token, tab), [token, tab]);
  const { loading, data: items, error, reload, setData } = useLoad(load);

  let body;
  if (loading) body = <PawLoader label="Đang tải tiền công…" />;
  else if (error) body = <LoadError title="Chưa tải được tiền công" message={error.message} onRetry={reload} />;
  else if (items.length === 0) {
    body = <EmptyState title={tab === "UNPAID" ? "Không còn khoản nào chờ trả" : "Chưa trả khoản nào"} />;
  } else {
    body = (
      <ul className="mt-5 space-y-5">
        {items.map((payout) => (
          <li key={keyOf(payout)}>
            {/* Trả xong thì khoản này chuyển sang tab "Đã trả", nên bỏ khỏi danh sách đang xem */}
            <PayoutCard payout={payout} sitter={payout.sitter} token={token} onDone={() => setData((current) => current.filter((item) => keyOf(item) !== keyOf(payout)))} />
          </li>
        ))}
      </ul>
    );
  }

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-4xl font-extrabold">Tiền công</h1>
        <button type="button" onClick={reload} className={button("white", "sm")}>
          Tải lại
        </button>
      </div>
      <p className="mt-2 text-cocoa/75">Chuyển khoản ở ngân hàng trước, rồi nhập mã chuyển khoản vào đây để ghi nhận.</p>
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

export default function PayoutsView() {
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
