import Link from "next/link";
import Logo from "@/components/layout/Logo";

const PAGES = [
  { href: "/admin", label: "Duyệt người chăm" },
  { href: "/admin/refunds", label: "Hoàn tiền" },
  { href: "/admin/payouts", label: "Tiền công" },
];

// Khung chung của các trang quản trị
export default function AdminShell({ children }) {
  return (
    <>
      <header className="border-b-2 border-cocoa/10 bg-cream">
        <div className="mx-auto flex min-h-20 max-w-5xl flex-wrap items-center justify-between gap-x-4 gap-y-2 px-5 py-3">
          <div className="flex items-center gap-3">
            <Logo />
            <span className="hidden rounded-full border-2 border-cocoa bg-lilac px-3 py-0.5 text-sm font-extrabold whitespace-nowrap sm:inline-block">Quản trị</span>
          </div>
          <nav aria-label="Quản trị" className="flex items-center gap-1 sm:gap-3">
            {PAGES.map((page) => (
              <Link key={page.href} href={page.href} className="rounded-full px-2 py-2 text-sm font-extrabold whitespace-nowrap hover:bg-peach sm:px-3 sm:text-base">
                {page.label}
              </Link>
            ))}
            <Link href="/" className="hidden font-extrabold whitespace-nowrap underline-offset-4 hover:underline sm:inline">
              Về trang chủ
            </Link>
          </nav>
        </div>
      </header>
      <main className="mx-auto w-full max-w-5xl flex-1 px-5 py-8">{children}</main>
    </>
  );
}
