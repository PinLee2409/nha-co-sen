// Hai chữ cuối là tên gọi, ví dụ "Nguyễn Minh Anh" -> "Minh Anh"
export function shortName(fullName) {
  const name = fullName.trim().split(/\s+/).slice(-2).join(" ");
  return name.length > 14 ? `${name.slice(0, 13)}…` : name;
}
