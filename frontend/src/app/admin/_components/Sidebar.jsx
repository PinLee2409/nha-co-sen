"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { Paw } from "@/components/art/Doodles";
import Icon from "@/components/ui/Icon";
import { adminSession } from "@/lib/session";
import { useAdmin } from "./adminContext";

// count: lấy số việc đang chờ từ số liệu chung để gắn cạnh mục menu
export const SECTIONS = [
  {
    items: [{ href: "/admin", label: "Tổng quan", icon: "grid" }],
  },
  {
    title: "Vận hành",
    items: [
      { href: "/admin/bookings", label: "Đơn đặt lịch", icon: "calendar", count: (counts) => counts.bookings },
      { href: "/admin/sitters", label: "Người chăm", icon: "shield", count: (counts) => counts.sitters },
      { href: "/admin/reviews", label: "Đánh giá", icon: "star" },
    ],
  },
  {
    title: "Tài chính",
    items: [
      { href: "/admin/refunds", label: "Hoàn tiền", icon: "refund", count: (counts) => counts.refunds },
      { href: "/admin/payouts", label: "Tiền công", icon: "wallet", count: (counts) => counts.payouts },
    ],
  },
];

export function Brand({ href = "/admin" }) {
  return (
    <Link href={href} className="flex items-center gap-2" aria-label="PawMew quản trị">
      <span className="grid size-8 place-items-center rounded-lg bg-pink text-cocoa">
        <Paw className="size-5" />
      </span>
      <span className="text-base font-extrabold">PawMew</span>
      <span className="rounded border border-current px-1.5 text-[0.6875rem] font-bold opacity-60">Admin</span>
    </Link>
  );
}

// counts: { bookings, sitters, refunds, payouts }, mục chưa tải được là undefined
export default function Sidebar({ counts, onNavigate }) {
  const pathname = usePathname();
  const { user } = useAdmin();

  return (
    <div className="flex min-h-full flex-col bg-stone-900 text-stone-100">
      <div className="flex h-14 items-center border-b border-white/10 px-4">
        <Brand />
      </div>

      <nav aria-label="Quản trị" className="space-y-5 px-3 py-4">
        {SECTIONS.map((section, index) => (
          <div key={index}>
            {section.title && <p className="mb-1 px-3 text-[0.6875rem] font-bold tracking-wide text-stone-500 uppercase">{section.title}</p>}
            <ul className="space-y-0.5">
              {section.items.map((item) => {
                const active = pathname === item.href;
                const count = item.count?.(counts);
                return (
                  <li key={item.href}>
                    <Link
                      href={item.href}
                      onClick={onNavigate}
                      aria-current={active ? "page" : undefined}
                      className={`flex h-9 items-center gap-3 rounded-md px-3 font-bold ${active ? "bg-white/12 text-white" : "text-stone-400 hover:bg-white/5 hover:text-white"}`}
                    >
                      <Icon name={item.icon} className={`size-4.5 ${active ? "text-pink" : ""}`} />
                      <span className="flex-1">{item.label}</span>
                      {count > 0 && <span className="min-w-5 rounded-full bg-pink px-1.5 text-center text-[0.6875rem] leading-5 text-cocoa tabular-nums">{count}</span>}
                    </Link>
                  </li>
                );
              })}
            </ul>
          </div>
        ))}
      </nav>

      <div className="mt-auto flex items-center gap-2 border-t border-white/10 px-4 py-3">
        <div className="min-w-0 flex-1">
          <p className="truncate font-bold">{user.fullName}</p>
          <p className="truncate text-xs text-stone-500">{user.email}</p>
        </div>
        <button type="button" onClick={() => adminSession.clearToken()} aria-label="Đăng xuất" title="Đăng xuất" className="grid size-8 shrink-0 cursor-pointer place-items-center rounded-md text-stone-400 hover:bg-white/10 hover:text-white">
          <Icon name="logout" className="size-4" />
        </button>
      </div>
    </div>
  );
}
