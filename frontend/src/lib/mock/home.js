// DỮ LIỆU MẪU: giá, địa chỉ, đánh giá đều là bịa để dựng giao diện. Thay bằng dữ liệu thật/API sau.
export const NAV = [
  { href: "/", label: "Trang chủ" },
  { href: "/#dich-vu", label: "Dịch vụ" },
  { href: "/#bang-gia", label: "Bảng giá" },
  { href: "/#ve-chung-toi", label: "Về chúng tôi" },
  { href: "/#lien-he", label: "Liên hệ" },
];

export const SERVICES = [
  { id: "hotel", name: "Khách sạn thú cưng", price: "Từ 180.000đ/đêm", color: "bg-peach", summary: "Phòng riêng ấm áp, có người trông cả ngày lẫn đêm.", details: ["Phòng riêng cho từng bé", "Dạo chơi 2 lần mỗi ngày", "Gửi ảnh cho bạn mỗi ngày"] },
  { id: "day", name: "Trông giữ theo ngày", price: "120.000đ/ngày", color: "bg-mint", summary: "Gửi sáng, đón chiều khi bạn bận việc.", details: ["Nhận bé từ 7:00", "Có giờ chơi và giờ ngủ trưa", "Đón trước 20:00"] },
  { id: "night", name: "Trông giữ qua đêm", price: "180.000đ/đêm", color: "bg-lilac", summary: "Bé ngủ ngoan, có người ở lại trực.", details: ["Ổ nằm sạch, đổi mỗi ngày", "Nhân viên trực đêm", "Bữa tối và bữa sáng"] },
  { id: "long", name: "Chăm sóc dài ngày", price: "Từ 150.000đ/ngày", color: "bg-pink", summary: "Cho chuyến về quê hay công tác dài.", details: ["Giá ưu đãi từ 7 ngày", "Theo dõi cân nặng, sức khỏe", "Nhật ký chăm sóc mỗi ngày"] },
  { id: "bath", name: "Tắm và vệ sinh", price: "Từ 150.000đ/lần", color: "bg-mint", summary: "Tắm thơm, sấy khô, cắt móng, vệ sinh tai.", details: ["Sữa tắm dịu nhẹ", "Sấy khô và chải lông", "Cắt móng, vệ sinh tai"] },
  { id: "ride", name: "Đưa đón thú cưng", price: "Từ 50.000đ/lượt", color: "bg-peach", summary: "Bận quá thì PawMew tới tận nhà đón bé.", details: ["Lồng vận chuyển riêng", "Hẹn giờ trước", "Phí tính theo quãng đường"] },
];

export const ROOMS = [
  { id: "standard", name: "Phòng tiêu chuẩn", price: 180000, color: "bg-peach", capacity: "1 bé", maxNights: 30, amenities: ["Ổ nằm êm", "Quạt mát", "Bát ăn riêng"] },
  { id: "comfort", name: "Phòng Comfort", price: 260000, color: "bg-mint", capacity: "1–2 bé cùng nhà", maxNights: 30, amenities: ["Cửa sổ đón nắng", "Điều hòa", "Đồ chơi riêng"] },
  { id: "vip", name: "Phòng VIP", price: 420000, color: "bg-lilac", capacity: "Tối đa 3 bé cùng nhà", maxNights: 14, amenities: ["Phòng rộng, có cây leo", "Camera xem trực tiếp", "Chăm riêng 1 kèm 1"] },
  { id: "yard", name: "Khu vui chơi chung", price: 0, color: "bg-pink", capacity: "8 bé mỗi lượt", maxNights: 30, amenities: ["Sân cỏ và bóng", "Chia nhóm theo cỡ bé", "Luôn có người trông"] },
];

export const REASONS = [
  { icon: "heart", title: "Chăm và theo dõi sát", text: "Ghi lại giờ ăn, giờ ngủ, tâm trạng của bé." },
  { icon: "shield", title: "Sạch sẽ, an toàn", text: "Khử khuẩn mỗi ngày, cửa hai lớp chống bé trốn." },
  { icon: "camera", title: "Ảnh mới mỗi ngày", text: "Ở xa vẫn thấy bé đang làm gì." },
  { icon: "bowl", title: "Ăn đúng khẩu phần", text: "Theo thức ăn quen của bé, tránh đồ dị ứng." },
  { icon: "user", title: "Người chăm yêu động vật", text: "Nhẹ nhàng, kiên nhẫn cả với bé nhát." },
  { icon: "phone", title: "Hỗ trợ khẩn cấp", text: "Báo bạn ngay và đưa bé đi thú y khi cần." },
];

export const STEPS = [
  { title: "Chọn dịch vụ", text: "Gửi theo ngày, qua đêm hay dài ngày.", color: "bg-peach" },
  { title: "Kể về bé", text: "Tên, giống, thói quen, thuốc, dị ứng.", color: "bg-pink" },
  { title: "Xác nhận lịch", text: "Chọn ngày gửi, ngày đón và xem chi phí.", color: "bg-lilac" },
  { title: "An tâm gửi bé", text: "Mang bé tới, hoặc để PawMew đón.", color: "bg-mint" },
];

export const GALLERY = [
  { id: "eat", caption: "Mochi ăn hết sạch bát", color: "bg-peach" },
  { id: "play", caption: "Bơ rượt bóng cả buổi", color: "bg-mint" },
  { id: "sleep", caption: "Mướp ngủ trưa quên đời", color: "bg-lilac" },
  { id: "bath", caption: "Đậu thơm phức sau tắm", color: "bg-pink" },
  { id: "cuddle", caption: "Sữa đòi ôm", color: "bg-peach" },
  { id: "friends", caption: "Hai đứa mới làm quen", color: "bg-mint" },
];

export const REVIEWS = [
  { owner: "Minh Anh", pet: "cat", petName: "mèo Mochi", stars: 5, color: "bg-peach", text: "Về quê 9 ngày mà tối nào cũng có ảnh. Mochi về không sụt ký nào." },
  { owner: "Quốc Huy", pet: "dog", petName: "cún Bơ", stars: 5, color: "bg-mint", text: "Bơ nhát người lạ, vậy mà hôm đón còn quyến luyến chưa chịu về." },
  { owner: "Thu Trang", pet: "cat", petName: "mèo Mướp", stars: 4, color: "bg-lilac", text: "Bé ăn kiêng được làm đúng dặn dò. Mong có thêm khung giờ đón buổi tối." },
];

export const FAQS = [
  { q: "Bé cần điều kiện gì để được nhận?", a: "Chó mèo từ 3 tháng tuổi, không đang mắc bệnh truyền nhiễm, đã tẩy giun và trị ve rận." },
  { q: "Có bắt buộc tiêm phòng không?", a: "Có. Bé cần sổ tiêm còn hạn, gồm mũi dại và mũi phòng bệnh theo loài." },
  { q: "Mình mang thức ăn riêng được không?", a: "Được, và nên mang để bé không lạ bụng. PawMew chia đúng khẩu phần bạn dặn." },
  { q: "Giá đã gồm những gì?", a: "Phòng, người chăm, nước uống, giờ chơi và ảnh cập nhật. Tắm, đưa đón và thức ăn của PawMew tính riêng." },
  { q: "Giờ gửi và đón bé?", a: "Từ 7:00 đến 20:00 mỗi ngày. Đón ngoài giờ cần hẹn trước." },
  { q: "Hủy lịch thì sao?", a: "Hủy trước 48 giờ không mất phí. Hủy trong vòng 48 giờ tính phí một đêm." },
];

export const CONTACT = {
  address: "123 Đường Mèo Mướp, Quận 3, TP. Hồ Chí Minh",
  phone: "0900 000 000",
  email: "xinchao@pawmew.example",
  hours: "7:00 – 20:00, cả tuần",
};

export const formatPrice = (value) => (value ? `${value.toLocaleString("vi-VN")}đ` : "Miễn phí");
