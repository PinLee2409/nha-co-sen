"use client";

import { useCallback, useState } from "react";
import { listAdminBookings } from "@/lib/api/booking";
import { formatDateTime } from "@/lib/booking";
import { formatMoney, SERVICES } from "@/lib/sitter";
import { useLoad } from "@/lib/useLoad";
import { useAdmin } from "../../../_components/adminContext";
import DataTable from "../../../_components/DataTable";
import { Badge, BookingBadge, Card, Empty, Failed, Loading, matches, PageHeader, SearchInput, Toolbar } from "../../../_components/ui";
import BookingActionDialog from "./BookingActionDialog";
import BookingDrawer from "./BookingDrawer";

const EMPTY = {
  ATTENTION: "Không có đơn nào bị kẹt",
  OPEN: "Không có đơn nào đang mở",
  CLOSED: "Chưa có đơn nào đóng",
};

const Contact = ({ name, phone }) => (
  <>
    <span className="block font-bold">{name}</span>
    <span className="block text-xs text-stone-500">{phone}</span>
  </>
);

const COLUMNS = [
  {
    key: "code",
    header: "Mã đơn",
    sort: (row) => row.bookingCode,
    cell: (row) => (
      <>
        <span className="block font-extrabold whitespace-nowrap">{row.bookingCode}</span>
        <span className="block text-xs text-stone-500">{row.serviceTypes.map((type) => SERVICES[type].label).join(", ")}</span>
      </>
    ),
  },
  { key: "start", header: "Lịch hẹn", hide: "sm", sort: (row) => Date.parse(row.serviceStartAt), cell: (row) => <span className="whitespace-nowrap">{formatDateTime(row.serviceStartAt)}</span> },
  { key: "customer", header: "Khách", hide: "md", sort: (row) => row.customerName, cell: (row) => <Contact name={row.customerName} phone={row.customerPhone} /> },
  { key: "sitter", header: "Người chăm", hide: "xl", sort: (row) => row.sitterName, cell: (row) => <Contact name={row.sitterName} phone={row.sitterPhone} /> },
  { key: "amount", header: "Giá trị", right: true, sort: (row) => row.totalAmount, cell: (row) => <span className="whitespace-nowrap tabular-nums">{formatMoney(row.totalAmount)}</span> },
  {
    key: "status",
    header: "Trạng thái",
    cell: (row) => (
      <span className="flex flex-wrap gap-1">
        <BookingBadge booking={row} />
        {row.missedStart && <Badge tone="red">Quá giờ</Badge>}
      </span>
    ),
  },
];

export default function BookingsAdminView() {
  const { token, bookings, refresh, notify } = useAdmin();
  const [tab, setTab] = useState("ATTENTION");
  const [query, setQuery] = useState("");
  const [openId, setOpenId] = useState(null);
  // { booking, action: "cancel" | "complete" }
  const [acting, setActing] = useState(null);
  const load = useCallback(() => listAdminBookings(token, tab), [token, tab]);
  const { loading, data: items, error, reload } = useLoad(load);

  const reloadAll = () => {
    reload();
    refresh();
  };

  const shown = items?.filter((row) => matches(query, [row.bookingCode, row.customerName, row.customerPhone, row.sitterName, row.sitterPhone])) ?? [];
  const open = items?.find((row) => row.id === openId);

  let body;
  if (loading) body = <Loading />;
  else if (error) body = <Failed title="Chưa tải được đơn đặt lịch" error={error} onRetry={reload} />;
  else if (items.length === 0) body = <Empty title={EMPTY[tab]} />;
  else if (shown.length === 0) body = <Empty title="Không tìm thấy đơn nào">Thử mã đơn, tên hoặc số điện thoại khác.</Empty>;
  else body = <DataTable key={tab} rows={shown} columns={COLUMNS} rowKey={(row) => row.id} onRowClick={(row) => setOpenId(row.id)} />;

  return (
    <div className="space-y-4">
      <PageHeader title="Đơn đặt lịch" description="Đơn quá giờ hẹn mà chưa bắt đầu nằm ở mục Cần xử lý." onReload={reloadAll} />
      <Card>
        <Toolbar
          value={tab}
          onChange={setTab}
          tabs={[
            { value: "ATTENTION", label: "Cần xử lý", count: bookings.data?.needsAttention },
            { value: "OPEN", label: "Đang mở", count: bookings.data?.open },
            { value: "CLOSED", label: "Đã đóng" },
          ]}
        >
          <SearchInput value={query} onChange={setQuery} placeholder="Mã đơn, tên, số điện thoại" />
        </Toolbar>
        {body}
      </Card>

      {open && (
        <BookingDrawer
          booking={open}
          onClose={() => setOpenId(null)}
          onAction={(action) => {
            setActing({ booking: open, action });
            setOpenId(null);
          }}
        />
      )}
      {acting && (
        <BookingActionDialog
          booking={acting.booking}
          action={acting.action}
          token={token}
          onClose={() => setActing(null)}
          onDone={() => {
            notify(acting.action === "cancel" ? `Đã huỷ đơn ${acting.booking.bookingCode}.` : `Đã đóng đơn ${acting.booking.bookingCode} là hoàn thành.`);
            setActing(null);
            reloadAll();
          }}
        />
      )}
    </div>
  );
}
