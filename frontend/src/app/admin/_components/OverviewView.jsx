"use client";

import Link from "next/link";
import Icon from "@/components/ui/Icon";
import { formatMoney } from "@/lib/sitter";
import { useAdmin } from "./adminContext";
import { adminButton, Badge, Card, Failed, Loading, PageHeader } from "./ui";

const MONEY_ROWS = [
  ["bookings", "Đơn đã thanh toán"],
  ["collected", "Khách đã trả"],
  ["refunded", "Hoàn lại cho khách"],
  ["sitterEarning", "Tiền công người chăm"],
  ["platformFee", "Phí nền tảng"],
];
const TH = "px-4 py-2.5 font-bold";

// Một chỉ số. resource chưa có số: đang tải hoặc lỗi.
function Stat({ label, resource, value, sub }) {
  const { data, error } = resource;
  return (
    <Card className="p-4">
      <p className="text-stone-500">{label}</p>
      <p className="mt-1 text-2xl font-extrabold tabular-nums">{data ? value(data) : error ? "–" : "…"}</p>
      <p className="mt-0.5 text-xs text-stone-500">{data ? sub(data) : error ? "Chưa tải được" : "Đang tải"}</p>
    </Card>
  );
}

function Tasks({ tasks }) {
  return (
    <table className="w-full">
      <thead className="border-b border-stone-200 bg-stone-50 text-xs text-stone-500">
        <tr>
          <th scope="col" className={`${TH} text-left`}>Việc</th>
          <th scope="col" className={`${TH} text-right`}>Số lượng</th>
          <th scope="col" className={`${TH} hidden text-right sm:table-cell`}>Số tiền</th>
          <th scope="col" className={TH}>
            <span className="sr-only">Mở</span>
          </th>
        </tr>
      </thead>
      <tbody className="divide-y divide-stone-100">
        {tasks.map((task) => (
          <tr key={task.href}>
            <th scope="row" className="px-4 py-3 text-left font-bold">{task.label}</th>
            <td className="px-4 py-3 text-right">
              {task.count === undefined ? "–" : task.count > 0 ? <Badge tone="amber">{task.count}</Badge> : <Badge tone="green">Xong</Badge>}
            </td>
            <td className="hidden px-4 py-3 text-right tabular-nums sm:table-cell">{task.amount > 0 ? formatMoney(task.amount) : "—"}</td>
            <td className="px-4 py-3 text-right">
              <Link href={task.href} aria-label={`Mở ${task.label.toLowerCase()}`} className={adminButton()}>
                Mở
                <Icon name="arrow" className="size-4" />
              </Link>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

function StatusBars({ summary }) {
  const rows = [
    ["Quá giờ, cần xử lý", summary.needsAttention],
    ["Đang mở", summary.open],
    ["Hoàn thành", summary.completed],
    ["Huỷ, từ chối, hết hạn", summary.dropped],
  ];
  const total = rows.reduce((sum, [, value]) => sum + value, 0);
  return (
    <div className="space-y-3 p-4">
      {rows.map(([label, value]) => (
        <div key={label}>
          <div className="flex justify-between gap-3">
            <span>{label}</span>
            <span className="font-extrabold tabular-nums">{value}</span>
          </div>
          <div aria-hidden="true" className="mt-1 h-2 rounded-full bg-stone-100">
            <div className="h-2 rounded-full bg-stone-700" style={{ width: `${total ? (value / total) * 100 : 0}%` }} />
          </div>
        </div>
      ))}
      <p className="border-t border-stone-100 pt-3 text-xs text-stone-500">Tổng cộng {total} đơn</p>
    </div>
  );
}

function MoneyTable({ money }) {
  return (
    <>
      <div className="overflow-x-auto">
        <table className="w-full">
          <thead className="border-b border-stone-200 bg-stone-50 text-xs text-stone-500">
            <tr>
              <th scope="col" className={`${TH} text-left`}>Khoản</th>
              <th scope="col" className={`${TH} text-right`}>Tháng này</th>
              <th scope="col" className={`${TH} text-right`}>Từ trước tới nay</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-stone-100">
            {MONEY_ROWS.map(([key, label]) => (
              <tr key={key}>
                <th scope="row" className="px-4 py-2.5 text-left font-bold">{label}</th>
                {[money.thisMonth, money.allTime].map((period, index) => (
                  <td key={index} className="px-4 py-2.5 text-right whitespace-nowrap tabular-nums">
                    {key === "bookings" ? period[key] : formatMoney(period[key])}
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <p className="border-t border-stone-200 px-4 py-2.5 text-xs text-stone-500">
        Tính theo ngày khách thanh toán. Đơn chưa chăm xong thì tiền chưa chia, nên ba dòng cuối có thể chưa bằng số khách đã trả.
      </p>
    </>
  );
}

export default function OverviewView() {
  const { sitters, bookings, money, refresh } = useAdmin();

  const tasks = [
    { href: "/admin/bookings", label: "Đơn quá giờ chưa bắt đầu", count: bookings.data?.needsAttention },
    { href: "/admin/sitters", label: "Hồ sơ chờ duyệt", count: sitters.data?.filter((sitter) => sitter.kycStatus === "PENDING").length },
    { href: "/admin/refunds", label: "Khoản chờ hoàn cho khách", count: money.data?.refunds.count, amount: money.data?.refunds.amount },
    { href: "/admin/payouts", label: "Người chăm chờ trả công", count: money.data?.payouts.count, amount: money.data?.payouts.amount },
  ];

  return (
    <div className="space-y-4">
      <PageHeader title="Tổng quan" description="Số liệu tháng này và việc đang chờ xử lý." onReload={refresh} />

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <Stat label="Khách trả tháng này" resource={money} value={(data) => formatMoney(data.thisMonth.collected)} sub={(data) => `Từ trước tới nay ${formatMoney(data.allTime.collected)}`} />
        <Stat label="Phí nền tảng tháng này" resource={money} value={(data) => formatMoney(data.thisMonth.platformFee)} sub={(data) => `Từ trước tới nay ${formatMoney(data.allTime.platformFee)}`} />
        <Stat label="Đơn mới tháng này" resource={bookings} value={(data) => data.createdThisMonth} sub={(data) => `${data.open} đơn đang mở`} />
        <Stat label="Đơn hoàn thành" resource={bookings} value={(data) => data.completed} sub={() => "Từ trước tới nay"} />
      </div>

      {sitters.error && (
        <Card>
          <Failed title="Chưa đếm được hồ sơ chờ duyệt" error={sitters.error} onRetry={sitters.reload} />
        </Card>
      )}

      <div className="grid gap-4 xl:grid-cols-[2fr_1fr]">
        <Card title="Cần xử lý">
          <Tasks tasks={tasks} />
        </Card>
        <Card title="Đơn theo trạng thái">
          {bookings.error ? <Failed title="Chưa tải được số đơn" error={bookings.error} onRetry={bookings.reload} /> : bookings.data ? <StatusBars summary={bookings.data} /> : <Loading />}
        </Card>
      </div>

      <Card title="Dòng tiền">
        {money.error ? <Failed title="Chưa tải được phần tiền" error={money.error} onRetry={money.reload} /> : money.data ? <MoneyTable money={money.data} /> : <Loading />}
      </Card>
    </div>
  );
}
