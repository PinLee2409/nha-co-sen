"use client";

import { useState, useSyncExternalStore } from "react";
import { PawLoader, EmptyState } from "@/components/ui/States";
import { FormError } from "@/components/ui/Form";
import { button } from "@/components/ui/button";
import { checkAvailability } from "@/lib/api/availability";
import { formatPrice } from "@/lib/mock/home";

const noop = () => () => {};
// Ngày hôm nay theo giờ máy người dùng, dạng yyyy-mm-dd
const today = () => new Date().toLocaleDateString("en-CA");

export default function QuickBooking() {
  const minDate = useSyncExternalStore(noop, today, () => "");
  const [form, setForm] = useState({ petType: "dog", checkIn: "", checkOut: "" });
  const [state, setState] = useState({ status: "idle" });

  function change(event) {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
    setState({ status: "idle" });
  }

  async function submit(event) {
    event.preventDefault();
    const { checkIn, checkOut } = form;
    if (!checkIn || !checkOut) return setState({ status: "error", message: "Chọn cả ngày gửi và ngày đón nha." });
    if (checkIn < today()) return setState({ status: "error", message: "Ngày gửi không được ở quá khứ." });
    if (checkOut <= checkIn) return setState({ status: "error", message: "Ngày đón phải sau ngày gửi." });

    setState({ status: "loading" });
    try {
      setState({ status: "done", ...(await checkAvailability(form)) });
    } catch {
      setState({ status: "error", message: "Chưa kiểm tra được chỗ trống, bạn thử lại nha." });
    }
  }

  const field = "h-12 w-full rounded-2xl border-2 border-cocoa/20 bg-cream px-4 font-bold";
  const petName = form.petType === "dog" ? "cún" : "mèo";

  return (
    <div id="dat-lich" className="rounded-[28px] border-2 border-cocoa bg-white p-5 shadow-soft sm:p-6">
      <form onSubmit={submit} noValidate className="grid items-end gap-4 sm:grid-cols-2 lg:grid-cols-[auto_1fr_1fr_auto]">
        <fieldset>
          <legend className="mb-1.5 pl-1 text-sm font-extrabold">Bé nhà bạn</legend>
          <div className="flex h-12 gap-1 rounded-full bg-cream p-1">
            {[["dog", "Chó"], ["cat", "Mèo"]].map(([value, label]) => (
              <label key={value} className="flex flex-1 cursor-pointer items-center justify-center rounded-full px-6 font-extrabold has-checked:bg-lilac has-focus-visible:outline-3 has-focus-visible:outline-cocoa">
                <input type="radio" name="petType" value={value} checked={form.petType === value} onChange={change} className="sr-only" />
                {label}
              </label>
            ))}
          </div>
        </fieldset>
        <label className="block">
          <span className="mb-1.5 block pl-1 text-sm font-extrabold">Ngày gửi</span>
          <input type="date" name="checkIn" min={minDate || undefined} value={form.checkIn} onChange={change} className={field} />
        </label>
        <label className="block">
          <span className="mb-1.5 block pl-1 text-sm font-extrabold">Ngày đón</span>
          <input type="date" name="checkOut" min={form.checkIn || minDate || undefined} value={form.checkOut} onChange={change} className={field} />
        </label>
        <button type="submit" disabled={state.status === "loading"} className={button("pink")}>
          Kiểm tra chỗ trống
        </button>
      </form>

      <div aria-live="polite">
        {state.status === "error" && (
          <div className="mt-4">
            <FormError message={state.message} />
          </div>
        )}
        {state.status === "loading" && <PawLoader label="Đang tìm phòng cho bé…" />}
        {state.status === "done" && state.rooms.length === 0 && (
          <EmptyState title="Hết phòng cho kỳ gửi này">
            Kỳ gửi {state.nights} đêm dài hơn mức đặt online. Bạn thử chọn tối đa 30 đêm nha.
          </EmptyState>
        )}
        {state.status === "done" && state.rooms.length > 0 && (
          <div className="mt-5">
            <p className="font-extrabold">
              Còn {state.rooms.length} loại phòng cho bé {petName}, {state.nights} đêm:
            </p>
            <ul className="mt-3 grid gap-3 md:grid-cols-3">
              {state.rooms.map((room) => (
                <li key={room.id} className={`${room.color} rounded-[20px] p-4`}>
                  <p className="font-display text-lg font-bold">{room.name}</p>
                  <p className="text-sm">{room.capacity}</p>
                  <p className="mt-1 font-extrabold">Tạm tính {formatPrice(room.price * state.nights)}</p>
                </li>
              ))}
            </ul>
            <p className="mt-3 text-sm text-cocoa/70">Đặt lịch online đang được làm. Đây là giá tạm tính, chưa giữ chỗ.</p>
          </div>
        )}
      </div>
    </div>
  );
}
