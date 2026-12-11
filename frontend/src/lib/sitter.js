// Trạng thái xét duyệt hồ sơ người chăm
export const KYC = {
  DRAFT: { label: "Chưa gửi duyệt", color: "bg-white", note: "Mở hồ sơ rồi bấm Gửi duyệt để quản trị viên xem." },
  PENDING: { label: "Chờ duyệt", color: "bg-peach", note: "PawMew đang xem hồ sơ của bạn." },
  VERIFIED: { label: "Đã duyệt", color: "bg-mint", note: "Bạn đã là người chăm được xác minh." },
  REJECTED: { label: "Bị từ chối", color: "bg-pink", note: "Xem lý do, sửa hồ sơ rồi gửi lại nha." },
};

// Loại dịch vụ của người chăm. Gửi lưu trú tính theo ngày nên không có số phút.
export const SERVICES = {
  BOARDING: {
    label: "Gửi lưu trú",
    unit: "ngày",
    color: "bg-lilac",
    art: "hotel",
    summary: "Bé ở lại nhà người chăm trong lúc bạn đi xa.",
    details: ["Có chỗ ngủ và người trông bé", "Cho ăn theo thói quen bạn dặn", "Hợp cho chuyến đi từ một ngày trở lên"],
  },
  WALKING: {
    label: "Dắt đi dạo",
    unit: "lần",
    color: "bg-mint",
    art: "walk",
    summary: "Người chăm đưa bé ra ngoài vận động khi bạn bận.",
    details: ["Mỗi lần từ 15 phút tới 8 tiếng", "Bé được đi, ngửi và xả năng lượng", "Hợp cho cún hiếu động"],
  },
  GROOMING: {
    label: "Tắm, chải chuốt",
    unit: "lần",
    color: "bg-pink",
    art: "bath",
    summary: "Cho bé thơm tho, gọn gàng.",
    details: ["Tắm và sấy khô", "Chải lông, gỡ rối", "Dặn trước nếu bé sợ nước hoặc máy sấy"],
  },
  DROP_IN: {
    label: "Ghé nhà chăm bé",
    unit: "lần",
    color: "bg-peach",
    art: "visit",
    summary: "Người chăm tới tận nhà, bé không phải đổi chỗ ở.",
    details: ["Cho ăn, thay nước, dọn vệ sinh", "Chơi với bé và báo tình hình", "Hợp cho mèo và bé nhát chỗ lạ"],
  },
};

// "Quận 1, TP.HCM"
export const formatPlace = ({ district, province }) => [district, province].filter(Boolean).join(", ");

export const formatMoney = (value) => `${Number(value).toLocaleString("vi-VN")} đ`;
