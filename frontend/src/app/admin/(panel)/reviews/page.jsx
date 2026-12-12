import ReviewsAdminView from "./_components/ReviewsAdminView";

// Trang chỉ hiện sau khi đăng nhập xong (AdminShell giữ lại), nên không đòi chuyển trang tức thì
export const instant = false;

export const metadata = { title: "Đánh giá | Quản trị PawMew", robots: { index: false } };

export default function AdminReviewsPage() {
  return <ReviewsAdminView />;
}
