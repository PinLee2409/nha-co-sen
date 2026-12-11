"use client";

import { useState } from "react";
import { Paw } from "@/components/art/Doodles";
import { CatFace, DogFace } from "@/components/art/Mascots";
import { button } from "@/components/ui/button";

const GENDERS = { MALE: "Đực", FEMALE: "Cái" };
const VACCINES = {
  UP_TO_DATE: ["Đã tiêm đủ", "bg-mint"],
  PARTIAL: ["Tiêm chưa đủ", "bg-peach"],
  UNKNOWN: ["Chưa rõ tiêm phòng", "bg-white"],
};

function age(birthDate) {
  const born = new Date(birthDate);
  const now = new Date();
  const months = (now.getFullYear() - born.getFullYear()) * 12 + now.getMonth() - born.getMonth() - (now.getDate() < born.getDate() ? 1 : 0);
  if (months < 1) return "Dưới 1 tháng";
  return months < 12 ? `${months} tháng` : `${Math.floor(months / 12)} tuổi`;
}

export default function PetCard({ pet, onEdit, onDelete }) {
  const [asking, setAsking] = useState(false);
  const [busy, setBusy] = useState(false);
  const [vaccine, vaccineColor] = VACCINES[pet.vaccinationStatus] ?? VACCINES.UNKNOWN;
  const isCat = pet.animalCategoryName === "Mèo";
  const isDog = pet.animalCategoryName === "Chó";
  const facts = [
    pet.breed || pet.animalCategoryName,
    GENDERS[pet.gender],
    pet.birthDate && age(pet.birthDate),
    pet.weightKg && `${Number(pet.weightKg).toLocaleString("vi-VN")} kg`,
    pet.isNeutered && "Đã triệt sản",
  ].filter(Boolean);

  async function remove() {
    setBusy(true);
    await onDelete(pet);
    setBusy(false);
    setAsking(false);
  }

  return (
    <article className={`${isCat ? "bg-lilac" : isDog ? "bg-peach" : "bg-mint"} flex h-full flex-col rounded-[28px] p-5`}>
      <div className="flex items-center gap-4">
        <span className="grid size-20 shrink-0 place-items-center rounded-full border-2 border-cocoa bg-cream">
          {isCat ? <CatFace fur="#fff" className="w-14" /> : isDog ? <DogFace className="w-14" /> : <Paw className="size-9" />}
        </span>
        <div className="min-w-0">
          <h3 className="text-2xl font-extrabold break-words">{pet.name}</h3>
          <p className="text-sm font-bold">{facts.join(" · ")}</p>
        </div>
      </div>
      <p className={`${vaccineColor} mt-4 self-start rounded-full border-2 border-cocoa px-3 py-0.5 text-sm font-extrabold`}>{vaccine}</p>
      {pet.medicalNotes && <p className="mt-3 rounded-2xl bg-white/70 px-4 py-2 text-sm break-words whitespace-pre-line">{pet.medicalNotes}</p>}

      <div className="mt-auto flex flex-wrap items-center gap-2 pt-4">
        {asking ? (
          <>
            <p className="w-full font-extrabold">Xoá hồ sơ bé {pet.name}?</p>
            <button type="button" onClick={remove} disabled={busy} className={button("pink", "sm")}>
              {busy ? "Đang xoá…" : "Xoá"}
            </button>
            <button type="button" onClick={() => setAsking(false)} disabled={busy} className={button("white", "sm")}>
              Giữ lại
            </button>
          </>
        ) : (
          <>
            <button type="button" onClick={() => onEdit(pet)} aria-label={`Sửa hồ sơ ${pet.name}`} className={button("white", "sm")}>
              Sửa
            </button>
            <button type="button" onClick={() => setAsking(true)} aria-label={`Xoá hồ sơ ${pet.name}`} className="cursor-pointer rounded-full px-3 py-2 text-sm font-extrabold underline-offset-4 hover:underline">
              Xoá
            </button>
          </>
        )}
      </div>
    </article>
  );
}
