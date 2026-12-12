"use client";

import { useEffect, useId, useRef, useState } from "react";
import { FormError } from "@/components/ui/Form";
import { actAsAdmin } from "@/lib/api/booking";
import { formatMoney } from "@/lib/sitter";
import Dialog from "../../../_components/Dialog";
import { adminButton } from "../../../_components/ui";

// Hỏi lại trước khi huỷ đơn hoặc đóng đơn là hoàn thành
export default function BookingActionDialog({ booking, action, token, onClose, onDone }) {
  const [reason, setReason] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const reasonId = useId();
  const reasonRef = useRef(null);
  const cancelling = action === "cancel";

  useEffect(() => reasonRef.current?.focus(), []);

  async function submit(event) {
    event.preventDefault();
    if (cancelling && !reason.trim()) {
      setError("Ghi lý do huỷ đơn nha.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      await actAsAdmin(token, booking.id, action, cancelling ? { reason } : undefined);
      onDone();
    } catch (failure) {
      setError(failure.message);
      setBusy(false);
    }
  }

  const consequence = !cancelling
    ? "Đơn sẽ đóng là hoàn thành và người chăm được ghi tiền công. Hai bên đã xác nhận chứ?"
    : booking.status === "CONFIRMED"
      ? `Khách được hoàn đủ ${formatMoney(booking.totalAmount)}, người chăm không có tiền công.`
      : "Đơn chưa thanh toán nên không phát sinh tiền.";

  return (
    <Dialog title={`${cancelling ? "Huỷ đơn" : "Đóng đơn"} ${booking.bookingCode}`} onClose={onClose}>
      <p className="rounded-md border border-amber-200 bg-amber-50 px-3 py-2.5 text-amber-900">{consequence}</p>
      <form onSubmit={submit} className="mt-4">
        {cancelling && (
          <>
            <label htmlFor={reasonId} className="mb-1 block font-bold">
              Lý do (chỉ quản trị viên thấy)
            </label>
            <textarea id={reasonId} ref={reasonRef} rows={3} maxLength={500} value={reason} onChange={(event) => setReason(event.target.value)} disabled={busy} className="w-full rounded-md border border-stone-300 px-3 py-2 outline-none focus:border-stone-900 focus:ring-1 focus:ring-stone-900" />
          </>
        )}
        <div className="mt-3 empty:hidden">
          <FormError message={error} />
        </div>
        <div className="mt-4 flex justify-end gap-2">
          <button type="button" onClick={onClose} disabled={busy} className={adminButton()}>
            Thôi
          </button>
          <button type="submit" disabled={busy} className={adminButton("primary")}>
            {busy ? "Đang xử lý…" : cancelling ? "Đúng, huỷ đơn" : "Đúng, hoàn thành"}
          </button>
        </div>
      </form>
    </Dialog>
  );
}
