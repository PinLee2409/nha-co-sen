"use client";

import Link from "next/link";
import { useCallback } from "react";
import RequireUser from "@/components/auth/RequireUser";
import { button } from "@/components/ui/button";
import { EmptyState, LoadError, PawLoader } from "@/components/ui/States";
import { listJobs, listMyBookings, listMyReviews } from "@/lib/api/booking";
import { listMyRefunds } from "@/lib/api/payment";
import { useLoad } from "@/lib/useLoad";
import BookingCard from "./BookingCard";

export default function BookingsView() {
  return (
    <RequireUser message="Đăng nhập để xem lịch đặt của bạn nha.">
      {({ user, token }) => (
        <>
          {user.role === "PET_SITTER" && (
            <Section title="Khách đặt bạn" token={token} load={listJobs} forSitter empty="Chưa có ai đặt lịch. Có đơn mới sẽ hiện ở đây." />
          )}
          <Section
            title="Bạn đã đặt"
            token={token}
            load={listMyBookings}
            withRefunds
            empty="Bạn chưa đặt lịch nào."
            action={
              <Link href="/sitters" className={button("pink")}>
                Tìm người chăm
              </Link>
            }
          />
        </>
      )}
    </RequireUser>
  );
}

function Section({ title, token, load, forSitter = false, withRefunds = false, empty, action }) {
  const loadSection = useCallback(() => {
    // Khoản hoàn tiền chỉ là phần thêm: lỗi thì vẫn hiện danh sách đơn
    const refunds = withRefunds ? listMyRefunds(token).catch(() => []) : Promise.resolve([]);
    // Không lấy được đánh giá thì review để trống (undefined): ẩn phần đánh giá thay vì mời đánh giá lại
    const reviews = listMyReviews(token).catch(() => null);
    return Promise.all([load(token), refunds, reviews]).then(([list, refundList, reviewList]) => ({ list, refunds: refundList, reviews: reviewList }));
  }, [token, load, withRefunds]);
  const { loading, data, error, reload, setData } = useLoad(loadSection);

  const replace = (booking) => {
    setData((current) => ({ ...current, list: current.list.map((item) => (item.id === booking.id ? booking : item)) }));
    // Huỷ đơn đã thanh toán có thể vừa tạo một khoản hoàn tiền
    if (withRefunds && booking.status === "CANCELLED") {
      listMyRefunds(token)
        .then((refunds) => setData((current) => ({ ...current, refunds })))
        .catch(() => {});
    }
  };
  const replaceRefund = (refund) =>
    setData((current) => ({ ...current, refunds: current.refunds.map((item) => (item.id === refund.id ? refund : item)) }));

  const addReview = (review) =>
    setData((current) => ({ ...current, reviews: [...current.reviews.filter((item) => item.bookingId !== review.bookingId), review] }));

  let body;
  if (loading) body = <PawLoader label="Đang tải lịch…" />;
  else if (error) body = <LoadError title="Chưa tải được lịch" message={error.message} onRetry={reload} />;
  else if (data.list.length === 0) body = <EmptyState title={empty} action={action} />;
  else {
    body = (
      <ul className="mt-4 space-y-4">
        {data.list.map((booking) => (
          <li key={booking.id}>
            <BookingCard
              booking={booking}
              token={token}
              forSitter={forSitter}
              onChange={replace}
              refund={data.refunds.find((item) => item.bookingId === booking.id)}
              onRefundChange={replaceRefund}
              review={data.reviews ? (data.reviews.find((item) => item.bookingId === booking.id) ?? null) : undefined}
              onReviewChange={addReview}
            />
          </li>
        ))}
      </ul>
    );
  }

  return (
    <section className="mt-8">
      <h2 className="text-2xl font-extrabold">{title}</h2>
      {body}
    </section>
  );
}
