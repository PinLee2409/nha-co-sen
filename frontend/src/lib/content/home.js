// Nội dung tĩnh của trang chủ, đầu trang và chân trang.
// Thông tin liên hệ là bịa để dựng giao diện: thay trước khi đưa lên thật.
export const NAV = [
  { href: "/", label: "Trang chủ" },
  { href: "/services", label: "Dịch vụ" },
  { href: "/pricing", label: "Bảng giá" },
  { href: "/#ve-chung-toi", label: "Về chúng tôi" },
  { href: "/#lien-he", label: "Liên hệ" },
];

export const REASONS = [
  { icon: "shield", title: "Người chăm được duyệt", text: "Hồ sơ được xem xét trước khi giá của họ hiện cho khách." },
  { icon: "star", title: "Giá rõ từ đầu", text: "Người chăm tự đặt giá, bạn xem trước ở trang Bảng giá." },
  { icon: "heart", title: "Hồ sơ riêng cho từng bé", text: "Giống, cân nặng, tiêm phòng, dị ứng ghi sẵn một chỗ." },
  { icon: "user", title: "Chọn đúng việc cần", text: "Gửi lưu trú, dắt đi dạo, tắm rửa hay ghé nhà chăm bé." },
];

export const STEPS = [
  { title: "Tạo tài khoản", text: "Chỉ cần email và mật khẩu.", color: "bg-peach" },
  { title: "Kể về bé", text: "Tên, giống, cân nặng, tiêm phòng, dị ứng.", color: "bg-pink" },
  { title: "Xem dịch vụ và giá", text: "Chọn việc bé cần và xem mức giá.", color: "bg-lilac" },
  { title: "Đặt lịch", text: "Chọn người chăm, ngày gửi rồi chờ họ nhận.", color: "bg-mint" },
];

export const GALLERY = [
  { id: "eat", caption: "Ăn hết sạch bát", color: "bg-peach" },
  { id: "play", caption: "Rượt bóng cả buổi", color: "bg-mint" },
  { id: "sleep", caption: "Ngủ trưa quên đời", color: "bg-lilac" },
  { id: "bath", caption: "Thơm phức sau tắm", color: "bg-pink" },
  { id: "cuddle", caption: "Đòi ôm", color: "bg-peach" },
  { id: "friends", caption: "Làm quen bạn mới", color: "bg-mint" },
];

export const FAQS = [
  { q: "PawMew hoạt động thế nào?", a: "Người chăm gửi hồ sơ, tự chọn dịch vụ và đặt giá. PawMew duyệt hồ sơ rồi giá của họ mới hiện cho khách." },
  { q: "Người chăm có được kiểm tra không?", a: "Có. Quản trị viên xem hồ sơ trước khi duyệt, và có thể thu hồi nếu thấy không ổn." },
  { q: "Giá do ai đặt?", a: "Từng người chăm tự đặt. Trang Bảng giá hiện mức thấp nhất của những người chăm đã được duyệt." },
  { q: "Mình đặt lịch được chưa?", a: "Được. Chọn người chăm, bấm Đặt lịch rồi chờ họ nhận trong 24 giờ. Khi họ nhận, bạn thanh toán qua VNPay để xác nhận lịch." },
  { q: "Mình nên chuẩn bị gì cho bé?", a: "Tạo hồ sơ cho bé trong Hồ sơ của tôi: giống, cân nặng, tiêm phòng, dị ứng và thói quen." },
  { q: "Làm sao để trở thành người chăm?", a: "Tạo tài khoản, vào Hồ sơ của tôi, bấm Đăng ký làm người chăm rồi chờ duyệt." },
];

export const CONTACT = {
  address: "123 Đường Mèo Mướp, Quận 3, TP. Hồ Chí Minh",
  phone: "0900 000 000",
  email: "xinchao@pawmew.example",
  hours: "7:00 – 20:00, cả tuần",
};
