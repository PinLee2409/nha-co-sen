import AdminLoginForm from "../_components/AdminLoginForm";
import { Brand } from "../_components/Sidebar";

export const metadata = { title: "Đăng nhập quản trị | PawMew", robots: { index: false } };

export default function AdminLoginPage() {
  return (
    <main className="admin grid flex-1 place-items-center bg-stone-100 px-5 py-12 text-sm text-stone-900">
      <div className="w-full max-w-sm">
        <div className="flex justify-center">
          <Brand href="/" />
        </div>
        <div className="mt-5 rounded-lg border border-stone-200 bg-white p-6 shadow-sm">
          <AdminLoginForm />
        </div>
      </div>
    </main>
  );
}
