"use client";

import { useState } from "react";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import { setRefundBankInfo } from "@/lib/api/payment";
import { formatBank, hasBank } from "@/lib/booking";
import { formatMoney } from "@/lib/sitter";
import BankFields, { EMPTY_BANK } from "@/components/ui/BankFields";

const REASON = { CANCELLATION: "huỷ đơn", DUPLICATE: "thanh toán trùng", ORPHANED: "đơn đã đóng" };

// Tình trạng hoàn tiền của đơn, cho khách: chờ nhập tài khoản, chờ chuyển, hoặc đã hoàn
export default function RefundNote({ refund, token, onChange }) {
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
      onChange(await setRefundBankInfo(token, refund.id, formatBank(fields)));
      setFields(EMPTY_BANK);
    } catch (failure) {
      setError(failure.message);
    }
    setBusy(false);
  }

  const money = formatMoney(refund.amount);
  const reason = REASON[refund.reason];

  if (refund.status === "COMPLETED") {
    return (
      <p className="mt-3 rounded-2xl bg-mint px-4 py-3 text-sm font-bold">
        Đã hoàn {money} ({reason}). Mã chuyển khoản: {refund.transferRef}.
      </p>
    );
  }
  if (refund.refundBankInfo) {
    return (
      <p className="mt-3 rounded-2xl bg-lilac px-4 py-3 text-sm font-bold">
        Đang chờ hoàn {money} ({reason}) về {refund.refundBankInfo}. PawMew chuyển khoản thủ công trong ít ngày làm việc.
      </p>
    );
  }
  return (
    <form onSubmit={save} className="mt-3 rounded-2xl bg-peach px-4 py-3">
      <p className="text-sm font-extrabold">Bạn được hoàn {money} ({reason}). Cho PawMew biết tài khoản để chuyển tiền nha.</p>
      <div className="mt-2">
        <BankFields fields={fields} onChange={setFields} disabled={busy} />
      </div>
      <button type="submit" disabled={busy} className={`${button("pink", "sm")} mt-3`}>
        {busy ? "Đang gửi…" : "Gửi tài khoản"}
      </button>
      <div className="mt-2 empty:hidden">
        <FormError message={error} />
      </div>
    </form>
  );
}
