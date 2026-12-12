import OverviewView from "../_components/OverviewView";

// Trang chỉ hiện sau khi đăng nhập xong (AdminShell giữ lại), nên không đòi chuyển trang tức thì
export const instant = false;

export const metadata = { title: "Tổng quan | Quản trị PawMew", robots: { index: false } };

export default function AdminPage() {
  return <OverviewView />;
}
