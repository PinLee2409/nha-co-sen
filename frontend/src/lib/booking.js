export const BOOKING_STATUS = {
  PENDING_SITTER: { label: "Chờ người chăm trả lời", color: "bg-peach" },
  AWAITING_PAYMENT: { label: "Đã nhận lịch", color: "bg-mint" },
  CONFIRMED: { label: "Đã xác nhận", color: "bg-mint" },
  IN_PROGRESS: { label: "Đang chăm", color: "bg-lilac" },
  COMPLETED: { label: "Hoàn thành", color: "bg-lilac" },
  REJECTED: { label: "Bị từ chối", color: "bg-pink" },
  EXPIRED: { label: "Đã hết hạn", color: "bg-white" },
  CANCELLED: { label: "Đã huỷ", color: "bg-white" },
};

export const CARE_ACTIVITY = {
  CHECK_IN: "Nhận bé",
  FEED: "Cho ăn",
  WALK: "Đi dạo",
  PLAY: "Vui chơi",
  MEDICATION: "Uống thuốc",
  HEALTH_NOTE: "Sức khoẻ",
  INCIDENT: "Sự cố",
  CHECK_OUT: "Trả bé",
};

// Mở khung chat Zalo theo số điện thoại
export const zaloLink = (phone) => `https://zalo.me/${phone.replace(/\D/g, "")}`;

// Dịch vụ diễn ra ở Việt Nam nên ngày giờ luôn hiểu theo giờ Việt Nam
export const toInstant = (date, time) => new Date(`${date}T${time}:00+07:00`).toISOString();

const DATE = { timeZone: "Asia/Ho_Chi_Minh", day: "2-digit", month: "2-digit", year: "numeric" };

export const formatDate = (value) => new Date(value).toLocaleDateString("vi-VN", DATE);

export const formatDateTime = (value) => new Date(value).toLocaleString("vi-VN", { ...DATE, hour: "2-digit", minute: "2-digit" });

// "2026-12-31" của hôm nay theo giờ Việt Nam, dùng cho thuộc tính min của ô ngày
export const today = () => new Date().toLocaleDateString("en-CA", { timeZone: "Asia/Ho_Chi_Minh" });

// Tài khoản nhận hoàn tiền: ba ô nhập gộp thành một dòng gửi lên server
export const formatBank = ({ bank, number, holder }) => [bank, number, holder].map((part) => part.trim()).filter(Boolean).join(" - ");
// Vì sao người chăm có khoản tiền công này
export const EARNING_REASON = { COMPLETED: "Chăm xong", CANCEL_LATE: "Khách huỷ sát giờ" };

export const hasBank = (fields) => Object.values(fields).every((part) => part.trim());
