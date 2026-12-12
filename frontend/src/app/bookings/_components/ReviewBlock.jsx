"use client";

import { useId, useState } from "react";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import Icon from "@/components/ui/Icon";
import Stars from "@/components/ui/Stars";
import { createReview, replyReview } from "@/lib/api/booking";

const WORDS = ["", "Tệ", "Chưa ổn", "Tạm được", "Tốt", "Tuyệt vời"];
const TEXTAREA = "w-full rounded-2xl border-2 border-cocoa/20 bg-white px-4 py-3 text-sm outline-none focus:border-cocoa";

// Đánh giá của một đơn đã chăm xong: khách chấm sao một lần, người chăm trả lời một lần
export default function ReviewBlock({ bookingId, token, forSitter, review, onChange }) {
  const [open, setOpen] = useState(false);
  const [rating, setRating] = useState(0);
  const [text, setText] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const name = useId();

  async function send(event, request) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      onChange(await request());
      setOpen(false);
      setText("");
    } catch (failure) {
      setError(failure.message);
    }
    setBusy(false);
  }

  const actions = (submit, disabled) => (
    <>
      <div className="mt-3 flex flex-wrap gap-2">
        <button type="submit" disabled={busy || disabled} className={button("pink", "sm")}>
          {busy ? "Đang gửi…" : submit}
        </button>
        <button type="button" onClick={() => setOpen(false)} disabled={busy} className={button("white", "sm")}>
          Để sau
        </button>
      </div>
      <div className="mt-2 empty:hidden">
        <FormError message={error} />
      </div>
    </>
  );

  if (review) {
    return (
      <div className="mt-3 rounded-2xl bg-cream p-4 text-sm">
        <p className="flex flex-wrap items-center gap-2 font-extrabold">
          {forSitter ? "Khách đánh giá" : "Bạn đã đánh giá"} <Stars value={review.rating} />
        </p>
        {review.comment && <p className="mt-1 break-words whitespace-pre-line">{review.comment}</p>}
        {review.reply && (
          <p className="mt-2 border-l-4 border-cocoa/20 pl-3 break-words whitespace-pre-line">
            <b>{forSitter ? "Bạn trả lời" : "Người chăm trả lời"}:</b> {review.reply}
          </p>
        )}
        {review.hidden && <p className="mt-2 text-cocoa/65">PawMew đã ẩn đánh giá này khỏi trang công khai.</p>}
        {forSitter &&
          !review.reply &&
          !review.hidden &&
          (open ? (
            <form onSubmit={(event) => send(event, () => replyReview(token, bookingId, text))} className="mt-3">
              <textarea value={text} onChange={(event) => setText(event.target.value)} rows={3} maxLength={1000} aria-label="Trả lời khách" placeholder="Cảm ơn khách, hoặc giải thích điều khách chưa vui" className={TEXTAREA} />
              <p className="mt-1 text-cocoa/65">Mọi người xem hồ sơ của bạn đều đọc được. Gửi rồi không sửa được.</p>
              {actions("Gửi trả lời", !text.trim())}
            </form>
          ) : (
            <button type="button" onClick={() => setOpen(true)} className={`${button("white", "sm")} mt-3`}>
              Trả lời
            </button>
          ))}
      </div>
    );
  }

  if (forSitter) return null;
  if (!open) {
    return (
      <button type="button" onClick={() => setOpen(true)} className={`${button("pink", "sm")} mt-3`}>
        Đánh giá người chăm
      </button>
    );
  }
  return (
    <form onSubmit={(event) => send(event, () => createReview(token, bookingId, { rating, comment: text }))} className="mt-3 rounded-2xl bg-cream p-4">
      <fieldset>
        <legend className="font-extrabold">Bạn thấy người chăm thế nào?</legend>
        <div className="mt-2 flex items-center">
          {[1, 2, 3, 4, 5].map((star) => (
            <label key={star} className="cursor-pointer rounded-full p-1 text-amber-500 has-focus-visible:outline-3 has-focus-visible:outline-cocoa">
              <input type="radio" name={name} value={star} checked={rating === star} onChange={() => setRating(star)} className="sr-only" />
              <span className="sr-only">{star} sao</span>
              <Icon name="star" filled={star <= rating} className="size-8" />
            </label>
          ))}
          <span className="ml-2 text-sm font-bold">{WORDS[rating]}</span>
        </div>
      </fieldset>
      <textarea value={text} onChange={(event) => setText(event.target.value)} rows={3} maxLength={1000} aria-label="Nhận xét" placeholder="Bé được chăm ra sao? (không bắt buộc)" className={`${TEXTAREA} mt-2`} />
      <p className="mt-1 text-sm text-cocoa/65">Hiện công khai cùng tên gọi của bạn. Gửi rồi không sửa được.</p>
      {actions("Gửi đánh giá", rating === 0)}
    </form>
  );
}
