import SittersView from "./_components/SittersView";

// Trang chỉ hiện sau khi đăng nhập xong (AdminShell giữ lại), nên không đòi chuyển trang tức thì
export const instant = false;

export const metadata = { title: "Người chăm | Quản trị PawMew", robots: { index: false } };

export default function AdminSittersPage() {
  return <SittersView />;
}
