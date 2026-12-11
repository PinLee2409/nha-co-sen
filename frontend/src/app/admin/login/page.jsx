import Logo from "@/components/layout/Logo";
import AdminLoginForm from "../_components/AdminLoginForm";

export const metadata = { title: "Đăng nhập quản trị | PawMew", robots: { index: false } };

export default function AdminLoginPage() {
  return (
    <main className="grid flex-1 place-items-center bg-lilac px-5 py-12">
      <div className="w-full max-w-md rounded-[28px] border-2 border-cocoa bg-cream p-7 shadow-soft sm:p-9">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <Logo />
          <span className="rounded-full border-2 border-cocoa bg-white px-3 py-0.5 text-sm font-extrabold">Quản trị</span>
        </div>
        <AdminLoginForm />
      </div>
    </main>
  );
}
