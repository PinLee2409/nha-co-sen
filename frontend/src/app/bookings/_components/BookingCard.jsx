"use client";

import { useState } from "react";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import { actOnBooking } from "@/lib/api/booking";
import { BOOKING_STATUS, formatDate, formatDateTime } from "@/lib/booking";
import { formatMoney, SERVICES } from "@/lib/sitter";

const VACCINES = { UNKNOWN: "Chưa rõ tiêm phòng", PARTIAL: "Tiêm chưa đủ", UP_TO_DATE: "Đã tiêm đủ" };

export default function BookingCard({ booking, token, forSitter, onChange }) {
  const [asking, setAsking] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const status = BOOKING_STATUS[booking.status];
  const pending = booking.status === "PENDING_SITTER";
  const upcoming = new Date(booking.serviceStartAt) > new Date();
  const canAnswer = forSitter && pending;
  const canCancel = upcoming && (booking.status === "AWAITING_PAYMENT" || (!forSitter && pending));
  const otherName = forSitter ? booking.customerName : booking.sitterName;
  const otherPhone = forSitter ? booking.customerPhone : booking.sitterPhone;

  async function act(action) {
    setBusy(true);
    setError("");
    try {
      onChange(await actOnBooking(token, booking.id, action));
      setAsking(false);
    } catch (failure) {
      setError(failure.message);
    }
    setBusy(false);
  }

  return (
    <article className="rounded-[28px] border-2 border-cocoa/15 bg-white p-5 shadow-soft sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <span className={`${status.color} rounded-full border-2 border-cocoa px-3 py-0.5 text-sm font-extrabold`}>
          {status.label}
          {booking.cancelledBy === "SITTER" && " bởi người chăm"}
          {booking.cancelledBy === "CUSTOMER" && " bởi khách"}
        </span>
        <span className="text-sm font-bold text-cocoa/65">{booking.bookingCode}</span>
      </div>

      <h3 className="mt-3 text-xl font-extrabold break-words">
        {forSitter ? "Khách" : "Người chăm"}: {otherName}
      </h3>
      {otherPhone && (
        <p className="font-bold">
          Số điện thoại:{" "}
          <a href={`tel:${otherPhone}`} className="underline underline-offset-4">
            {otherPhone}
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
      {booking.status === "AWAITING_PAYMENT" && <p className="text-sm text-cocoa/65">Thanh toán online sắp có, hai bên tự liên hệ nha.</p>}

      {(canAnswer || canCancel) && (
        <div className="mt-4 flex flex-wrap items-center gap-2">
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
          {canCancel &&
            (asking ? (
              <>
                <p className="w-full font-extrabold">Huỷ đơn này?</p>
                <button type="button" onClick={() => act("cancel")} disabled={busy} className={button("pink", "sm")}>
                  {busy ? "Đang huỷ…" : "Huỷ đơn"}
                </button>
                <button type="button" onClick={() => setAsking(false)} disabled={busy} className={button("white", "sm")}>
                  Giữ lại
                </button>
              </>
            ) : (
              <button type="button" onClick={() => setAsking(true)} className="cursor-pointer rounded-full px-3 py-2 text-sm font-extrabold underline-offset-4 hover:underline">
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
