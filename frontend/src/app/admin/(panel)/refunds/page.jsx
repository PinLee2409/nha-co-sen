import RefundsView from "./_components/RefundsView";

// Trang chỉ hiện sau khi đăng nhập xong (AdminShell giữ lại), nên không đòi chuyển trang tức thì
export const instant = false;

export const metadata = { title: "Hoàn tiền | Quản trị PawMew", robots: { index: false } };

export default function AdminRefundsPage() {
  return <RefundsView />;
}
