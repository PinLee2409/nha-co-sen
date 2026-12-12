"use client";

import { useCallback } from "react";
import { button } from "@/components/ui/button";
import Stars, { RatingSummary } from "@/components/ui/Stars";
import { listSitterReviews } from "@/lib/api/booking";
import { formatDate } from "@/lib/booking";
import { useLoad } from "@/lib/useLoad";

// Phần đánh giá tải riêng: lỗi ở đây không làm mất hồ sơ và nút đặt lịch
export default function SitterReviews({ sitterId, rating, count }) {
  const load = useCallback(() => listSitterReviews(sitterId), [sitterId]);
  const { loading, data, error, reload } = useLoad(load);

  let body;
  if (loading) body = <p className="mt-2 text-sm text-cocoa/65">Đang tải đánh giá…</p>;
  else if (error) {
    body = (
      <p className="mt-2 text-sm">
        Chưa tải được đánh giá.{" "}
        <button type="button" onClick={reload} className={button("white", "sm")}>
          Thử lại
        </button>
      </p>
    );
  } else if (data.length > 0) {
    body = (
      <ul className="mt-4 space-y-3">
        {data.map((review) => (
          <li key={review.bookingId} className="rounded-[28px] border-2 border-cocoa/15 bg-white p-5">
            <p className="flex flex-wrap items-center gap-2">
              <b>{review.reviewerName}</b>
              <Stars value={review.rating} />
              <span className="text-sm text-cocoa/65">{formatDate(review.createdAt)}</span>
            </p>
            {review.comment && <p className="mt-2 break-words whitespace-pre-line">{review.comment}</p>}
            {review.reply && (
              <p className="mt-3 border-l-4 border-cocoa/20 pl-3 text-sm break-words whitespace-pre-line">
                <b>Người chăm trả lời:</b> {review.reply}
              </p>
            )}
          </li>
        ))}
      </ul>
    );
  }

  return (
    <section className="mt-8">
      <h2 className="text-2xl font-extrabold">Đánh giá của khách</h2>
      <RatingSummary rating={rating} count={count} className="mt-2" />
      {body}
    </section>
  );
}
