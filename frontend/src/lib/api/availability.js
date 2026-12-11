// Kiểm tra chỗ trống: đang giả lập. Khi booking-service có API thì thay phần thân hàm.
import { ROOMS } from "@/lib/mock/home";

const DAY = 86_400_000;

export async function checkAvailability({ checkIn, checkOut }) {
  await new Promise((resolve) => setTimeout(resolve, 900));
  const nights = Math.round((new Date(checkOut) - new Date(checkIn)) / DAY);
  const rooms = ROOMS.filter((room) => room.price > 0 && nights <= room.maxNights);
  return { nights, rooms };
}
