import PayoutsView from "./_components/PayoutsView";

// Trang chỉ hiện sau khi đăng nhập xong (AdminShell giữ lại), nên không đòi chuyển trang tức thì
export const instant = false;

export const metadata = { title: "Tiền công | Quản trị PawMew", robots: { index: false } };

export default function AdminPayoutsPage() {
  return <PayoutsView />;
}
