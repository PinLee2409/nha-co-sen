"use client";

import Link from "next/link";
import { useState } from "react";
import Icon from "@/components/ui/Icon";
import { button } from "@/components/ui/button";
import { NAV } from "@/lib/content/home";
import { useToken } from "@/lib/session";
import Logo from "./Logo";
import NotificationBell from "./NotificationBell";

export default function SiteHeader() {
  const [open, setOpen] = useState(false);
  const token = useToken();
  const account = token ? { href: "/me", label: "Hồ sơ của tôi" } : { href: "/login", label: "Đăng nhập" };
  const close = () => setOpen(false);

  return (
    <header className="sticky top-0 z-30 border-b-2 border-cocoa/10 bg-cream">
      <div className="mx-auto flex h-20 max-w-6xl items-center justify-between gap-4 px-5">
        <Logo />
        <nav aria-label="Chính" className="hidden lg:flex xl:gap-1">
          {NAV.map((item) => (
            <Link key={item.href} href={item.href} className="rounded-full px-2 py-2 font-bold whitespace-nowrap hover:bg-peach xl:px-3">
              {item.label}
            </Link>
          ))}
        </nav>
        <div className="flex items-center gap-2 whitespace-nowrap">
          <Link href={account.href} title={account.label} className="hidden items-center gap-1.5 rounded-full px-2 py-2 font-extrabold hover:bg-lilac sm:flex xl:px-3">
            <Icon name="user" />
            {/* Đã đăng nhập thì có thêm chuông và lịch: ở khoảng lg chỉ còn icon để thanh menu không tràn */}
            <span className={token ? "lg:sr-only xl:not-sr-only" : ""}>{account.label}</span>
          </Link>
          {token && <NotificationBell token={token} />}
          {token && (
            <Link href="/bookings" aria-label="Lịch của tôi" title="Lịch của tôi" className="hidden size-10 place-items-center rounded-full hover:bg-mint sm:grid">
              <Icon name="calendar" />
            </Link>
          )}
          <div className="hidden sm:block">
            <Link href="/sitters" className={button("pink", "sm")}>
              Tìm người chăm
            </Link>
          </div>
          <button
            type="button"
            onClick={() => setOpen((value) => !value)}
            aria-expanded={open}
            aria-label="Menu"
            className="grid size-11 cursor-pointer place-items-center rounded-full border-2 border-cocoa bg-white lg:hidden"
          >
            <Icon name={open ? "close" : "menu"} />
          </button>
        </div>
      </div>
      {open && (
        <nav aria-label="Trên điện thoại" className="flex flex-col gap-1 border-t-2 border-cocoa/10 px-5 py-4 lg:hidden">
          {[...NAV, ...(token ? [{ href: "/bookings", label: "Lịch của tôi" }, { href: "/notifications", label: "Thông báo" }] : []), account].map((item) => (
            <Link key={item.href} href={item.href} onClick={close} className="rounded-2xl px-4 py-3 font-bold hover:bg-peach">
              {item.label}
            </Link>
          ))}
          <Link href="/sitters" onClick={close} className={`${button("pink")} mt-2`}>
            Tìm người chăm
          </Link>
        </nav>
      )}
    </header>
  );
}
