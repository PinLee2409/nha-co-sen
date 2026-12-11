"use client";

import { useState } from "react";
import { button } from "@/components/ui/button";
import { formatMoney, SERVICES } from "@/lib/sitter";

export default function ServiceCard({ service, onEdit, onDelete }) {
  const [asking, setAsking] = useState(false);
  const [busy, setBusy] = useState(false);
  const type = SERVICES[service.serviceType];
  const name = `${type.label} cho ${service.animalCategoryName.toLowerCase()}`;
  const facts = [
    service.durationMinutes && `${service.durationMinutes} phút`,
    service.maxPetWeightKg && `Bé tối đa ${Number(service.maxPetWeightKg).toLocaleString("vi-VN")} kg`,
  ].filter(Boolean);

  async function remove() {
    setBusy(true);
    await onDelete(service);
    setBusy(false);
    setAsking(false);
  }

  return (
    <article className={`${service.isActive ? type.color : "bg-white"} flex h-full flex-col rounded-[28px] border-2 border-cocoa/15 p-5`}>
      <h3 className="text-xl font-extrabold">{name}</h3>
      <p className="mt-1">
        <span className="text-2xl font-extrabold">{formatMoney(service.basePrice)}</span>
        <span className="font-bold"> / {type.unit}</span>
      </p>
      {facts.length > 0 && <p className="text-sm font-bold">{facts.join(" · ")}</p>}
      {!service.isActive && <p className="mt-2 self-start rounded-full border-2 border-cocoa px-3 py-0.5 text-sm font-extrabold">Đang tạm ngưng</p>}
      {service.description && <p className="mt-3 text-sm break-words whitespace-pre-line">{service.description}</p>}

      <div className="mt-auto flex flex-wrap items-center gap-2 pt-4">
        {asking ? (
          <>
            <p className="w-full font-extrabold">Xoá dịch vụ này?</p>
            <button type="button" onClick={remove} disabled={busy} className={button("pink", "sm")}>
              {busy ? "Đang xoá…" : "Xoá"}
            </button>
            <button type="button" onClick={() => setAsking(false)} disabled={busy} className={button("white", "sm")}>
              Giữ lại
            </button>
          </>
        ) : (
          <>
            <button type="button" onClick={() => onEdit(service)} aria-label={`Sửa ${name}`} className={button("white", "sm")}>
              Sửa
            </button>
            <button type="button" onClick={() => setAsking(true)} aria-label={`Xoá ${name}`} className="cursor-pointer rounded-full px-3 py-2 text-sm font-extrabold underline-offset-4 hover:underline">
              Xoá
            </button>
          </>
        )}
      </div>
    </article>
  );
}
