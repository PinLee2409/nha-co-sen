"use client";

import Link from "next/link";
import { useCallback, useState } from "react";
import RequireUser from "@/components/auth/RequireUser";
import BankFields, { EMPTY_BANK } from "@/components/ui/BankFields";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import { EmptyState, LoadError, PawLoader } from "@/components/ui/States";
import { getMyEarnings, setPayoutBankInfo } from "@/lib/api/payment";
import { EARNING_REASON, formatBank, formatDateTime, hasBank } from "@/lib/booking";
import { formatMoney } from "@/lib/sitter";
import { useLoad } from "@/lib/useLoad";

function BankAccount({ bankInfo, token, onSaved }) {
  const [editing, setEditing] = useState(false);
  const [fields, setFields] = useState(EMPTY_BANK);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  async function save(event) {
    event.preventDefault();
    if (!hasBank(fields)) {
      setError("Nhập đủ ngân hàng, số tài khoản và tên chủ tài khoản nha.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      onSaved(await setPayoutBankInfo(token, formatBank(fields)));
      setFields(EMPTY_BANK);
      setEditing(false);
    } catch (failure) {
      setError(failure.message);
    }
    setBusy(false);
  }

  if (bankInfo && !editing) {
    return (
      <div className="mt-5 flex flex-wrap items-center justify-between gap-3 rounded-[28px] border-2 border-cocoa/15 bg-white px-5 py-4">
        <p className="font-bold break-words">Nhận tiền vào: {bankInfo}</p>
        <button type="button" onClick={() => setEditing(true)} className={button("white", "sm")}>
          Đổi tài khoản
        </button>
      </div>
    );
  }
  return (
    <form onSubmit={save} className="mt-5 rounded-[28px] border-2 border-cocoa bg-peach px-5 py-4">
      <p className="mb-3 font-extrabold">{bankInfo ? "Đổi tài khoản nhận tiền" : "Cho PawMew biết tài khoản để trả tiền công nha."}</p>
      <BankFields fields={fields} onChange={setFields} disabled={busy} />
      <div className="mt-3 flex flex-wrap gap-3">
        <button type="submit" disabled={busy} className={button("pink", "sm")}>
          {busy ? "Đang lưu…" : "Lưu tài khoản"}
        </button>
        {bankInfo && (
          <button type="button" onClick={() => setEditing(false)} disabled={busy} className={button("white", "sm")}>
            Thôi
          </button>
        )}
      </div>
      <div className="mt-2 empty:hidden">
        <FormError message={error} />
      </div>
    </form>
  );
}

function Earnings({ token }) {
  const load = useCallback(() => getMyEarnings(token), [token]);
  const { loading, data, error, reload, setData } = useLoad(load);

  if (loading) return <PawLoader label="Đang tính tiền công…" />;
  if (error) return <LoadError title="Chưa tải được tiền công" message={error.message} onRetry={reload} />;

  return (
    <>
      <div className="mt-5 grid gap-3 sm:grid-cols-2">
        <div className="rounded-[28px] border-2 border-cocoa bg-lilac px-5 py-4">
          <p className="text-sm font-extrabold">Đang chờ PawMew trả</p>
          <p className="text-3xl font-extrabold">{formatMoney(data.unpaidTotal)}</p>
        </div>
        <div className="rounded-[28px] border-2 border-cocoa bg-mint px-5 py-4">
          <p className="text-sm font-extrabold">Đã nhận</p>
          <p className="text-3xl font-extrabold">{formatMoney(data.paidTotal)}</p>
        </div>
      </div>
      <BankAccount bankInfo={data.bankInfo} token={token} onSaved={(next) => setData(() => next)} />

      <h2 className="mt-10 text-2xl font-extrabold">Từng đơn</h2>
      {data.items.length === 0 ? (
        <EmptyState title="Chưa có tiền công nào">Chăm xong đơn đầu tiên đã thanh toán, tiền công sẽ hiện ở đây.</EmptyState>
      ) : (
        <ul className="mt-4 space-y-3">
          {data.items.map((item) => (
            <li key={item.id} className="rounded-2xl border-2 border-cocoa/15 bg-white px-5 py-4">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="font-extrabold">Đơn {item.bookingCode}</span>
                <span className="text-xl font-extrabold">{formatMoney(item.amount)}</span>
              </div>
              <p className="text-sm text-cocoa/65">
                {EARNING_REASON[item.type]}, {formatDateTime(item.settledAt)}
              </p>
              <p className="mt-1 text-sm font-bold">
                {item.status === "PAID"
                  ? `Đã trả lúc ${formatDateTime(item.paidAt)}. Mã chuyển khoản: ${item.transferRef}`
                  : "Đang chờ trả"}
              </p>
            </li>
          ))}
        </ul>
      )}
    </>
  );
}

export default function EarningsView() {
  return (
    <RequireUser message="Đăng nhập để xem tiền công nha.">
      {({ token }) => (
        <>
          <Link href="/me/sitter" className="font-extrabold underline-offset-4 hover:underline">
            ← Hồ sơ người chăm
          </Link>
          <h1 className="mt-3 text-4xl font-extrabold">Tiền công</h1>
          <p className="mt-2 text-cocoa/75">
            Bạn nhận 90% giá đơn khi chăm xong. PawMew chuyển khoản và báo cho bạn khi đã chuyển.
          </p>
          <Earnings key={token} token={token} />
        </>
      )}
    </RequireUser>
  );
}
