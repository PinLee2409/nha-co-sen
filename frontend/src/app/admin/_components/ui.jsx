"use client";

// Mảnh ghép riêng của khu quản trị: nền trung tính, chữ nhỏ, ít trang trí
import { useState } from "react";
import Icon from "@/components/ui/Icon";
import { BOOKING_STATUS } from "@/lib/booking";

const TONES = {
  primary: "border-stone-900 bg-stone-900 text-white hover:bg-stone-700",
  ghost: "border-stone-300 bg-white text-stone-700 hover:bg-stone-50",
  danger: "border-red-200 bg-white text-red-700 hover:bg-red-50",
};

export const adminButton = (tone = "ghost") =>
  `inline-flex h-9 shrink-0 cursor-pointer items-center justify-center gap-1.5 rounded-md border px-3 text-sm font-bold whitespace-nowrap disabled:cursor-not-allowed disabled:opacity-50 ${TONES[tone]}`;

export const INPUT =
  "h-9 w-full rounded-md border border-stone-300 bg-white px-3 text-sm outline-none focus:border-stone-900 focus:ring-1 focus:ring-stone-900 disabled:bg-stone-100";

export function PageHeader({ title, description, onReload }) {
  return (
    <header className="flex flex-wrap items-center justify-between gap-3">
      <div>
        <h1 className="text-xl font-extrabold">{title}</h1>
        {description && <p className="text-stone-500">{description}</p>}
      </div>
      {onReload && (
        <button type="button" onClick={onReload} className={adminButton()}>
          <Icon name="refresh" className="size-4" />
          Làm mới
        </button>
      )}
    </header>
  );
}

export function Card({ title, action, children, className = "" }) {
  return (
    <section className={`overflow-hidden rounded-lg border border-stone-200 bg-white shadow-xs ${className}`}>
      {title && (
        <div className="flex items-center justify-between gap-3 border-b border-stone-200 px-4 py-3">
          <h2 className="font-extrabold">{title}</h2>
          {action}
        </div>
      )}
      {children}
    </section>
  );
}

// Thanh công cụ trên đầu bảng: tab bên trái, ô tìm bên phải. tabs: [{ value, label, count? }]
export function Toolbar({ tabs, value, onChange, children }) {
  return (
    <div className="flex flex-wrap items-center justify-between gap-x-4 border-b border-stone-200 px-4">
      <div className="flex flex-wrap gap-x-5">
        {tabs.map((tab) => {
          const active = tab.value === value;
          return (
            <button
              key={tab.value}
              type="button"
              onClick={() => onChange(tab.value)}
              aria-pressed={active}
              className={`-mb-px flex h-12 cursor-pointer items-center gap-2 border-b-2 font-bold ${active ? "border-stone-900" : "border-transparent text-stone-500 hover:text-stone-900"}`}
            >
              {tab.label}
              {tab.count !== undefined && <span className="rounded-full bg-stone-100 px-1.5 text-xs text-stone-600 tabular-nums">{tab.count}</span>}
            </button>
          );
        })}
      </div>
      {children && <div className="w-full py-2 sm:w-72">{children}</div>}
    </div>
  );
}

export function SearchInput({ value, onChange, placeholder }) {
  return (
    <label className="relative block">
      <span className="sr-only">{placeholder}</span>
      <Icon name="search" className="pointer-events-none absolute top-1/2 left-2.5 size-4 -translate-y-1/2 text-stone-400" />
      <input type="search" value={value} onChange={(event) => onChange(event.target.value)} placeholder={placeholder} className={`${INPUT} pl-8`} />
    </label>
  );
}

// Tìm không phân biệt hoa thường và dấu tiếng Việt: gõ "nguyen" vẫn ra "Nguyễn"
const plain = (text) => (text ?? "").normalize("NFD").replace(/[̀-ͯ]/g, "").replace(/đ/gi, "d").toLowerCase();

export const matches = (query, values) => values.some((value) => plain(value).includes(plain(query.trim())));

const BADGES = {
  gray: "bg-stone-100 text-stone-700 ring-stone-200",
  green: "bg-emerald-50 text-emerald-800 ring-emerald-200",
  amber: "bg-amber-50 text-amber-800 ring-amber-200",
  red: "bg-red-50 text-red-700 ring-red-200",
  blue: "bg-sky-50 text-sky-800 ring-sky-200",
};

export function Badge({ tone = "gray", children }) {
  return <span className={`${BADGES[tone]} inline-flex items-center rounded-md px-2 py-0.5 text-xs font-bold whitespace-nowrap ring-1 ring-inset`}>{children}</span>;
}

const BOOKING_TONE = {
  PENDING_SITTER: "amber",
  AWAITING_PAYMENT: "amber",
  CONFIRMED: "blue",
  IN_PROGRESS: "blue",
  COMPLETED: "green",
  REJECTED: "red",
  EXPIRED: "gray",
  CANCELLED: "gray",
};
const CANCELLED_BY = { CUSTOMER: " bởi khách", SITTER: " bởi người chăm", ADMIN: " bởi PawMew" };

export function BookingBadge({ booking }) {
  return (
    <Badge tone={BOOKING_TONE[booking.status]}>
      {BOOKING_STATUS[booking.status].label}
      {CANCELLED_BY[booking.cancelledBy]}
    </Badge>
  );
}

// Chữ cái đầu của tên gọi (tên riêng đứng cuối trong tiếng Việt)
export function Person({ name, sub }) {
  const initial = name?.trim().split(/\s+/).at(-1)?.[0]?.toUpperCase() ?? "?";
  return (
    <span className="flex items-center gap-2.5">
      <span aria-hidden="true" className="grid size-8 shrink-0 place-items-center rounded-full bg-stone-200 text-xs font-extrabold text-stone-600">
        {initial}
      </span>
      <span className="min-w-0">
        <span className="block font-bold">{name}</span>
        {sub && <span className="block text-xs text-stone-500">{sub}</span>}
      </span>
    </span>
  );
}

export function Info({ label, children }) {
  return (
    <div>
      <dt className="text-xs text-stone-500">{label}</dt>
      <dd className="font-bold break-words whitespace-pre-line">{children || "Chưa điền"}</dd>
    </div>
  );
}

export function Loading() {
  return (
    <div role="status" aria-label="Đang tải" className="space-y-3 p-4 motion-safe:animate-pulse">
      {[0, 1, 2, 3].map((row) => (
        <div key={row} className="h-6 rounded bg-stone-100" />
      ))}
    </div>
  );
}

export function Empty({ title, children }) {
  return (
    <div className="px-6 py-12 text-center">
      <p className="font-extrabold">{title}</p>
      {children && <div className="mt-2 text-stone-500">{children}</div>}
    </div>
  );
}

export function Failed({ title, error, onRetry }) {
  return (
    <div className="flex flex-wrap items-center justify-between gap-3 px-4 py-4">
      <div role="alert">
        <p className="font-bold text-red-700">{title}</p>
        <p className="text-stone-500">{error.message}</p>
      </div>
      <button type="button" onClick={onRetry} className={adminButton()}>
        Thử lại
      </button>
    </div>
  );
}

// Chép số tài khoản, số tiền để dán sang app ngân hàng
export function CopyButton({ text, label }) {
  const [done, setDone] = useState(false);

  async function copy() {
    try {
      await navigator.clipboard.writeText(text);
      setDone(true);
      setTimeout(() => setDone(false), 1500);
    } catch {
      // Trình duyệt không cho chép thì người dùng vẫn bôi đen chép tay được
    }
  }

  return (
    <button type="button" onClick={copy} aria-label={label} title={label} className="grid size-7 shrink-0 cursor-pointer place-items-center rounded-md text-stone-500 hover:bg-stone-100 hover:text-stone-900">
      <Icon name={done ? "check" : "copy"} className="size-4" />
    </button>
  );
}
