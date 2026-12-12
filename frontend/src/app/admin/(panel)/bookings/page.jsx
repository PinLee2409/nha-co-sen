import BookingsAdminView from "./_components/BookingsAdminView";

// Trang chỉ hiện sau khi đăng nhập xong (AdminShell giữ lại), nên không đòi chuyển trang tức thì
export const instant = false;

export const metadata = { title: "Đơn đặt lịch | Quản trị PawMew", robots: { index: false } };

export default function AdminBookingsPage() {
  return <BookingsAdminView />;
}
