"use client";

import { useState } from "react";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import { actOnBooking } from "@/lib/api/booking";
import { getCancelQuote, startPayment } from "@/lib/api/payment";
import { BOOKING_STATUS, formatBank, formatDate, formatDateTime, hasBank, zaloLink } from "@/lib/booking";
import { formatMoney, SERVICES } from "@/lib/sitter";
import BankFields, { EMPTY_BANK } from "@/components/ui/BankFields";
import CareLog from "./CareLog";
import RefundNote from "./RefundNote";
import ReviewBlock from "./ReviewBlock";

const VACCINES = { UNKNOWN: "Chưa rõ tiêm phòng", PARTIAL: "Tiêm chưa đủ", UP_TO_DATE: "Đã tiêm đủ" };

export default function BookingCard({ booking, token, forSitter, onChange, refund, onRefundChange, review, onReviewChange }) {
  const [asking, setAsking] = useState(false);
  // Hoàn thành là chốt tiền công, nên hỏi lại một lần
  const [finishing, setFinishing] = useState(false);
  // Đơn đã thanh toán: số tiền hoàn báo trước khi huỷ ({ error } nếu chưa lấy được)
  const [quote, setQuote] = useState(null);
  const [bank, setBank] = useState(EMPTY_BANK);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const status = BOOKING_STATUS[booking.status];
  const pending = booking.status === "PENDING_SITTER";
  const upcoming = new Date(booking.serviceStartAt) > new Date();
  const canAnswer = forSitter && pending;
  const awaitingPayment = booking.status === "AWAITING_PAYMENT";
  const canPay = !forSitter && awaitingPayment && upcoming;
  const paid = booking.status === "CONFIRMED";
  // Người chăm bấm khi nhận bé và khi trả bé; server cho biết mốc sớm nhất được bấm
  const startOpen = booking.startFrom && new Date(booking.startFrom) <= new Date();
  const completeOpen = booking.completeFrom && new Date(booking.completeFrom) <= new Date();
  const canStart = forSitter && paid && startOpen;
  const canComplete = forSitter && booking.status === "IN_PROGRESS" && completeOpen;
  const canCancel = upcoming && (awaitingPayment || paid || (!forSitter && pending));
  const otherName = forSitter ? booking.customerName : booking.sitterName;
  const otherPhone = forSitter ? booking.customerPhone : booking.sitterPhone;

  async function act(action, body) {
    setBusy(true);
    setError("");
    try {
      onChange(await actOnBooking(token, booking.id, action, body));
      setAsking(false);
    } catch (failure) {
      setError(failure.message);
    }
    setBusy(false);
  }

  // Đơn đã thanh toán thì cho khách thấy trước mình được hoàn bao nhiêu
  async function askToCancel() {
    setAsking(true);
    setError("");
    if (!paid) return;
    setQuote(null);
    try {
      setQuote(await getCancelQuote(token, booking.id));
    } catch (failure) {
      setQuote({ error: failure.message });
    }
  }

  function cancel() {
    const filled = Object.values(bank).filter((part) => part.trim()).length;
    if (filled > 0 && !hasBank(bank)) {
      setError("Nhập đủ ba ô tài khoản, hoặc để trống và nhập sau nha.");
      return;
    }
    act("cancel", filled > 0 ? { refundBankInfo: formatBank(bank) } : undefined);
  }

  // Chuyển sang trang thanh toán của VNPay; thanh toán xong VNPay đưa khách về /payments/vnpay-return
  async function pay() {
    setBusy(true);
    setError("");
    try {
      const { paymentUrl } = await startPayment(token, booking.id);
      window.location.assign(paymentUrl);
    } catch (failure) {
      setError(failure.message);
      setBusy(false);
    }
  }

  return (
    <article className="rounded-[28px] border-2 border-cocoa/15 bg-white p-5 shadow-soft sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <span className={`${status.color} rounded-full border-2 border-cocoa px-3 py-0.5 text-sm font-extrabold`}>
          {status.label}
          {booking.cancelledBy === "SITTER" && " bởi người chăm"}
          {booking.cancelledBy === "CUSTOMER" && " bởi khách"}
          {booking.cancelledBy === "ADMIN" && " bởi PawMew"}
        </span>
        <span className="text-sm font-bold text-cocoa/65">{booking.bookingCode}</span>
      </div>

      <h3 className="mt-3 text-xl font-extrabold break-words">
        {forSitter ? "Khách" : "Người chăm"}: {otherName}
      </h3>
      {otherPhone && (
        <p className="flex flex-wrap items-center gap-x-3 gap-y-2 font-bold">
          Số điện thoại:
          <a href={`tel:${otherPhone}`} className="underline underline-offset-4">
            {otherPhone}
          </a>
          <a href={zaloLink(otherPhone)} target="_blank" rel="noreferrer" className={button("mint", "sm")}>
            Nhắn Zalo
          </a>
        </p>
      )}

      {booking.details.map((detail) => (
        <div key={detail.serviceType} className={`${SERVICES[detail.serviceType].color} mt-3 rounded-2xl p-4`}>
          <p className="font-extrabold">{SERVICES[detail.serviceType].label}</p>
          <p className="text-sm font-bold">
            {detail.serviceType === "BOARDING"
              ? `${formatDateTime(booking.serviceStartAt)} → ${formatDate(booking.serviceEndAt)} (${detail.units} ngày)`
              : formatDateTime(booking.serviceStartAt)}
          </p>
          <p className="mt-1 text-sm break-words">
            {detail.serviceLocation === "CUSTOMER_HOME" ? "Tại nhà khách" : "Tại nhà người chăm"}:{" "}
            {[detail.serviceAddress, detail.serviceDistrict, detail.serviceProvince].filter(Boolean).join(", ")}
          </p>
          {detail.addressNote && <p className="text-sm break-words">Chỉ đường: {detail.addressNote}</p>}
          <ul className="mt-2 space-y-1 text-sm">
            {detail.pets.map((pet) => (
              <li key={pet.name + pet.lineAmount} className="break-words">
                <span className="font-extrabold">{pet.name}</span>
                {[pet.species, pet.breed, pet.weightKg && `${pet.weightKg} kg`, VACCINES[pet.vaccinationStatus]].filter(Boolean).map((fact) => ` · ${fact}`)}
                {pet.medicalNotes && <span className="block">Lưu ý sức khoẻ: {pet.medicalNotes}</span>}
              </li>
            ))}
          </ul>
        </div>
      ))}

      {booking.customerNote && <p className="mt-3 text-sm break-words whitespace-pre-line">Lời dặn: {booking.customerNote}</p>}
      <p className="mt-3">
        <span className="font-bold">Tổng </span>
        <span className="text-2xl font-extrabold">{formatMoney(booking.totalAmount)}</span>
      </p>
      {pending && <p className="text-sm text-cocoa/65">Hạn trả lời: {formatDateTime(booking.sitterResponseDeadline)}</p>}
      {refund && !forSitter && <RefundNote key={refund.id + refund.status} refund={refund} token={token} onChange={onRefundChange} />}
      {(booking.status === "IN_PROGRESS" || booking.status === "COMPLETED") && (
        <CareLog key={booking.status} bookingId={booking.id} token={token} forSitter={forSitter} live={booking.status === "IN_PROGRESS"} />
      )}
      {booking.status === "COMPLETED" && review !== undefined && (
        <ReviewBlock bookingId={booking.id} token={token} forSitter={forSitter} review={review} onChange={onReviewChange} />
      )}
      {awaitingPayment && (
        <p className="text-sm text-cocoa/65">
          {forSitter ? "Chờ khách thanh toán để xác nhận lịch." : "Thanh toán qua VNPay để xác nhận lịch."}
        </p>
      )}

      {forSitter && paid && !startOpen && booking.startFrom && (
        <p className="text-sm text-cocoa/65">Nút Bắt đầu chăm mở lúc {formatDateTime(booking.startFrom)}.</p>
      )}
      {forSitter && booking.status === "IN_PROGRESS" && !completeOpen && booking.completeFrom && (
        <p className="text-sm text-cocoa/65">Nút Hoàn thành mở từ ngày {formatDate(booking.completeFrom)}.</p>
      )}

      {(canAnswer || canPay || canCancel || canStart || canComplete) && (
        <div className="mt-4 flex flex-wrap items-center gap-2">
          {canPay && (
            <button type="button" onClick={pay} disabled={busy} className={button("pink", "sm")}>
              {busy ? "Đang chuyển sang VNPay…" : `Thanh toán ${formatMoney(booking.totalAmount)}`}
            </button>
          )}
          {canAnswer && (
            <>
              <button type="button" onClick={() => act("accept")} disabled={busy} className={button("mint", "sm")}>
                Nhận lịch
              </button>
              <button type="button" onClick={() => act("reject")} disabled={busy} className={button("white", "sm")}>
                Từ chối
              </button>
            </>
          )}
          {canStart && (
            <button type="button" onClick={() => act("start")} disabled={busy} className={button("mint", "sm")}>
              {busy ? "Đang lưu…" : "Bắt đầu chăm"}
            </button>
          )}
          {canComplete &&
            (finishing ? (
              <div className="w-full">
                <p className="font-extrabold">Bạn đã trả bé cho khách rồi chứ?</p>
                <div className="mt-3 flex flex-wrap gap-2">
                  <button type="button" onClick={() => act("complete")} disabled={busy} className={button("mint", "sm")}>
                    {busy ? "Đang lưu…" : "Đúng, hoàn thành"}
                  </button>
                  <button type="button" onClick={() => setFinishing(false)} disabled={busy} className={button("white", "sm")}>
                    Chưa
                  </button>
                </div>
              </div>
            ) : (
              <button type="button" onClick={() => setFinishing(true)} className={button("mint", "sm")}>
                Hoàn thành
              </button>
            ))}
          {canCancel &&
            (asking ? (
              <div className="w-full">
                <p className="font-extrabold">Huỷ đơn này?</p>
                {paid && <CancelQuote quote={quote} forSitter={forSitter} bank={bank} onBank={setBank} busy={busy} />}
                <div className="mt-3 flex flex-wrap gap-2">
                  <button type="button" onClick={cancel} disabled={busy || (paid && (!quote || quote.error))} className={button("pink", "sm")}>
                    {busy ? "Đang huỷ…" : "Huỷ đơn"}
                  </button>
                  <button type="button" onClick={() => setAsking(false)} disabled={busy} className={button("white", "sm")}>
                    Giữ lại
                  </button>
                </div>
              </div>
            ) : (
              <button type="button" onClick={askToCancel} className="cursor-pointer rounded-full px-3 py-2 text-sm font-extrabold underline-offset-4 hover:underline">
                Huỷ đơn
              </button>
            ))}
        </div>
      )}
      <div className="mt-3 empty:hidden">
        <FormError message={error} />
      </div>
    </article>
  );
}

// Báo trước số tiền khi huỷ đơn đã thanh toán, theo chính sách: huỷ trước hạn 24 giờ được hoàn đủ
function CancelQuote({ quote, forSitter, bank, onBank, busy }) {
  if (!quote) return <p className="mt-2 text-sm text-cocoa/65">Đang tính tiền hoàn…</p>;
  if (quote.error) return <p className="mt-2 text-sm font-bold text-alert">{quote.error}</p>;
  if (forSitter) {
    return (
      <p className="mt-2 text-sm">
        Khách sẽ được hoàn đủ {formatMoney(quote.refund)}.
        {quote.late && " Đơn này sát giờ bắt đầu (dưới 24 giờ) nên việc huỷ sẽ được ghi nhận."}
      </p>
    );
  }
  return (
    <div className="mt-2 text-sm">
      {quote.late ? (
        <p>
          Còn dưới 24 giờ nên không huỷ miễn phí được. Bạn được hoàn <b>{formatMoney(quote.refund)}</b>; người chăm giữ {formatMoney(quote.sitterEarning)}, phí nền tảng{" "}
          {formatMoney(quote.platformFee)}.
        </p>
      ) : (
        <p>
          Huỷ sớm nên bạn được hoàn đủ <b>{formatMoney(quote.refund)}</b>.
        </p>
      )}
      {quote.refund > 0 && (
        <div className="mt-2">
          <p className="mb-1 font-bold">Tài khoản nhận hoàn tiền (có thể nhập sau):</p>
          <BankFields fields={bank} onChange={onBank} disabled={busy} />
        </div>
      )}
    </div>
  );
}
