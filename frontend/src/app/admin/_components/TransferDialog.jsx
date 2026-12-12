"use client";

import { useEffect, useId, useRef, useState } from "react";
import { FormError } from "@/components/ui/Form";
import { formatMoney } from "@/lib/sitter";
import Dialog from "./Dialog";
import { adminButton, CopyButton, INPUT } from "./ui";

// Hộp ghi nhận một lần chuyển khoản (hoàn tiền hoặc trả công). onSubmit(mã) ném lỗi thì hộp giữ nguyên và báo lỗi.
export default function TransferDialog({ title, who, amount, bankInfo, onSubmit, onClose }) {
  const [reference, setReference] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const inputId = useId();
  const inputRef = useRef(null);

  // Lúc mở, hộp thoại trỏ vào nút đầu tiên; đưa con trỏ về ô mã (autoFocus chạy trước khi hộp mở nên không ăn)
  useEffect(() => inputRef.current.focus(), []);

  async function submit(event) {
    event.preventDefault();
    if (!reference.trim()) {
      setError("Nhập mã chuyển khoản nha.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      await onSubmit(reference.trim());
    } catch (failure) {
      setError(failure.message);
      setBusy(false);
    }
  }

  return (
    <Dialog title={title} onClose={onClose}>
      <p className="text-stone-500">Chuyển khoản ở ngân hàng trước, rồi nhập mã vào đây để ghi nhận.</p>
      <dl className="mt-3 divide-y divide-stone-100 rounded-md border border-stone-200 px-3">
        <div className="py-2">
          <dt className="text-xs text-stone-500">{who.label}</dt>
          <dd className="font-bold break-words">{who.value}</dd>
        </div>
        <div className="flex items-center justify-between gap-3 py-2">
          <div>
            <dt className="text-xs text-stone-500">Số tiền</dt>
            <dd className="text-lg font-extrabold tabular-nums">{formatMoney(amount)}</dd>
          </div>
          <CopyButton text={String(amount)} label="Chép số tiền" />
        </div>
        <div className="flex items-center justify-between gap-3 py-2">
          <div className="min-w-0">
            <dt className="text-xs text-stone-500">Tài khoản nhận</dt>
            <dd className="font-bold break-words">{bankInfo}</dd>
          </div>
          <CopyButton text={bankInfo} label="Chép tài khoản nhận" />
        </div>
      </dl>
      <form onSubmit={submit} noValidate className="mt-4">
        <label htmlFor={inputId} className="mb-1 block font-bold">
          Mã chuyển khoản
        </label>
        <input id={inputId} ref={inputRef} value={reference} onChange={(event) => setReference(event.target.value)} disabled={busy} maxLength={100} autoComplete="off" className={INPUT} />
        <div className="mt-3 empty:hidden">
          <FormError message={error} />
        </div>
        <div className="mt-4 flex justify-end gap-2">
          <button type="button" onClick={onClose} disabled={busy} className={adminButton()}>
            Thôi
          </button>
          <button type="submit" disabled={busy} className={adminButton("primary")}>
            {busy ? "Đang lưu…" : "Đã chuyển khoản"}
          </button>
        </div>
      </form>
    </Dialog>
  );
}
