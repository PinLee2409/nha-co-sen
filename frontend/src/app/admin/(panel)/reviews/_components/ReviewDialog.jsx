"use client";

import { useId, useState } from "react";
import { FormError } from "@/components/ui/Form";
import Stars from "@/components/ui/Stars";
import { actOnReview } from "@/lib/api/booking";
import { formatDateTime } from "@/lib/booking";
import Dialog from "../../../_components/Dialog";
import { adminButton, Info } from "../../../_components/ui";

// Đọc đầy đủ một đánh giá, rồi ẩn (phải ghi lý do) hoặc hiện lại
export default function ReviewDialog({ review, token, onClose, onDone }) {
  const [reason, setReason] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const reasonId = useId();

  async function submit(event) {
    event.preventDefault();
    if (!review.hidden && !reason.trim()) {
      setError("Ghi lý do ẩn nha.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      await actOnReview(token, review.id, review.hidden ? "unhide" : "hide", review.hidden ? undefined : { reason });
      onDone();
    } catch (failure) {
      setError(failure.message);
      setBusy(false);
    }
  }

  return (
    <Dialog title={`Đánh giá đơn ${review.bookingCode}`} onClose={onClose}>
      <p className="flex flex-wrap items-center gap-2 font-bold">
        <Stars value={review.rating} />
        {review.reviewerName} đánh giá {review.sitterName}
      </p>
      <dl className="mt-3 space-y-3">
        <Info label={`Nhận xét, gửi ${formatDateTime(review.createdAt)}`}>{review.comment ?? "Chỉ chấm sao"}</Info>
        {review.reply && <Info label="Người chăm trả lời">{review.reply}</Info>}
        {review.hidden && <Info label="Lý do ẩn">{review.hiddenReason}</Info>}
      </dl>

      <form onSubmit={submit} className="mt-4 border-t border-stone-200 pt-4">
        {review.hidden ? (
          <p className="text-stone-500">Hiện lại thì đánh giá lên trang công khai và được tính vào điểm trung bình.</p>
        ) : (
          <>
            <label htmlFor={reasonId} className="mb-1 block font-bold">
              Lý do ẩn (chỉ quản trị viên thấy)
            </label>
            <textarea id={reasonId} rows={3} maxLength={500} value={reason} onChange={(event) => setReason(event.target.value)} disabled={busy} className="w-full rounded-md border border-stone-300 px-3 py-2 outline-none focus:border-stone-900 focus:ring-1 focus:ring-stone-900" />
            <p className="mt-1 text-xs text-stone-500">Đánh giá rời khỏi trang công khai và điểm trung bình. Hiện lại được bất cứ lúc nào.</p>
          </>
        )}
        <div className="mt-3 empty:hidden">
          <FormError message={error} />
        </div>
        <div className="mt-4 flex justify-end gap-2">
          <button type="button" onClick={onClose} disabled={busy} className={adminButton()}>
            Đóng
          </button>
          <button type="submit" disabled={busy} className={adminButton(review.hidden ? "primary" : "danger")}>
            {busy ? "Đang xử lý…" : review.hidden ? "Hiện lại" : "Ẩn đánh giá"}
          </button>
        </div>
      </form>
    </Dialog>
  );
}
