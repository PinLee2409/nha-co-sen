// Trạng thái xét duyệt hồ sơ người chăm
export const KYC = {
  DRAFT: { label: "Chưa gửi duyệt", color: "bg-white", note: "Mở hồ sơ rồi bấm Gửi duyệt để quản trị viên xem." },
  PENDING: { label: "Chờ duyệt", color: "bg-peach", note: "PawMew đang xem hồ sơ của bạn." },
  VERIFIED: { label: "Đã duyệt", color: "bg-mint", note: "Bạn đã là người chăm được xác minh." },
  REJECTED: { label: "Bị từ chối", color: "bg-pink", note: "Xem lý do, sửa hồ sơ rồi gửi lại nha." },
};

// Loại dịch vụ của người chăm. Gửi lưu trú tính theo ngày nên không có số phút.
export const SERVICES = {
  BOARDING: { label: "Gửi lưu trú", unit: "ngày", color: "bg-lilac" },
  WALKING: { label: "Dắt đi dạo", unit: "lần", color: "bg-mint" },
  GROOMING: { label: "Tắm, chải chuốt", unit: "lần", color: "bg-pink" },
  DROP_IN: { label: "Ghé nhà chăm bé", unit: "lần", color: "bg-peach" },
};

export const formatMoney = (value) => `${Number(value).toLocaleString("vi-VN")} đ`;
