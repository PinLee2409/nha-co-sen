import Logo from "@/components/layout/Logo";
import Link from "next/link";
import AdminView from "./_components/AdminView";

export const metadata = { title: "Quản trị | PawMew", robots: { index: false } };

export default function AdminPage() {
  return (
    <>
      <header className="border-b-2 border-cocoa/10 bg-cream">
        <div className="mx-auto flex h-20 max-w-5xl items-center justify-between gap-4 px-5">
          <div className="flex items-center gap-3">
            <Logo />
            <span className="hidden rounded-full border-2 border-cocoa bg-lilac px-3 py-0.5 text-sm font-extrabold whitespace-nowrap sm:inline-block">Quản trị</span>
          </div>
          <Link href="/" className="font-extrabold whitespace-nowrap underline-offset-4 hover:underline">
            Về trang chủ
          </Link>
        </div>
      </header>
      <main className="mx-auto w-full max-w-5xl flex-1 px-5 py-8">
        <AdminView />
      </main>
    </>
  );
}
