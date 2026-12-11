// Cửa ngõ duy nhất gọi API. next.config chuyển /api sang API Gateway (Spring Cloud).
const OFFLINE = "Chưa kết nối được máy chủ. Kiểm tra gateway và identity đang chạy rồi thử lại.";

export class ApiError extends Error {
  constructor(message, status = 0) {
    super(message);
    this.status = status;
  }
}

export async function apiFetch(path, { method = "GET", body, token } = {}) {
  const headers = {};
  if (body) headers["Content-Type"] = "application/json";
  if (token) headers.Authorization = `Bearer ${token}`;

  let response;
  try {
    response = await fetch(`/api${path}`, { method, headers, body: body && JSON.stringify(body) });
  } catch {
    throw new ApiError(OFFLINE);
  }
  if (response.status === 204) return null;
  const data = await response.json().catch(() => null);
  if (!response.ok || !data) {
    throw new ApiError(data?.message || OFFLINE, response.status);
  }
  return data;
}
