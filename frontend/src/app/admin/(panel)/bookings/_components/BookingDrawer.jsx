import Icon from "@/components/ui/Icon";
import { formatDateTime } from "@/lib/booking";
import { formatMoney, SERVICES } from "@/lib/sitter";
import Dialog from "../../../_components/Dialog";
import { adminButton, BookingBadge, Info } from "../../../_components/ui";
import DrawerCareLog from "./DrawerCareLog";

function Contact({ role, name, phone }) {
  return (
    <div className="flex items-center justify-between gap-3 py-2.5">
      <dl>
        <Info label={role}>{name}</Info>
      </dl>
      {phone && (
        <a href={`tel:${phone}`} className={adminButton()}>
          <Icon name="phone" className="size-4" />
          {phone}
        </a>
      )}
    </div>
  );
}

export default function BookingDrawer({ booking, onAction, onClose }) {
  const footer = (booking.canCancel || booking.canComplete) && (
    <>
      {booking.canCancel && (
        <button type="button" onClick={() => onAction("cancel")} className={adminButton("danger")}>
          Huỷ đơn
        </button>
      )}
      {booking.canComplete && (
        <button type="button" onClick={() => onAction("complete")} className={adminButton("primary")}>
          Đã chăm xong
        </button>
      )}
    </>
  );

  return (
    <Dialog drawer title={`Đơn ${booking.bookingCode}`} onClose={onClose} footer={footer}>
      <BookingBadge booking={booking} />
      {booking.missedStart && (
        <p className="mt-3 flex gap-2 rounded-md border border-amber-200 bg-amber-50 px-3 py-2.5 text-amber-900">
          <Icon name="clock" className="mt-0.5 size-4 shrink-0" />
          Đã qua giờ hẹn mà người chăm chưa bấm Bắt đầu chăm. Gọi hỏi hai bên trước khi xử lý.
        </p>
      )}
      <dl className="mt-4 grid gap-4 sm:grid-cols-2">
        <Info label="Dịch vụ">{booking.serviceTypes.map((type) => SERVICES[type].label).join(", ")}</Info>
        <Info label="Giá trị">{formatMoney(booking.totalAmount)}</Info>
        <Info label="Bắt đầu">{formatDateTime(booking.serviceStartAt)}</Info>
        <Info label="Kết thúc">{formatDateTime(booking.serviceEndAt)}</Info>
        {booking.cancelReason && (
          <div className="sm:col-span-2">
            <Info label="Lý do huỷ">{booking.cancelReason}</Info>
          </div>
        )}
      </dl>
      <div className="mt-5 divide-y divide-stone-100 border-y border-stone-200">
        <Contact role="Khách" name={booking.customerName} phone={booking.customerPhone} />
        <Contact role="Người chăm" name={booking.sitterName} phone={booking.sitterPhone} />
      </div>
      <DrawerCareLog bookingId={booking.id} />
    </Dialog>
  );
}
