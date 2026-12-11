"use client";

import Link from "next/link";
import { useParams } from "next/navigation";
import { useEffect, useState } from "react";
import { button } from "@/components/ui/button";
import { EmptyState, PawLoader } from "@/components/ui/States";
import { getSitter } from "@/lib/api/identity";
import { formatMoney, formatPlace, SERVICES } from "@/lib/sitter";
import Initial from "./Initial";

const BACK = (
  <Link href="/sitters" className="font-extrabold underline underline-offset-4">
    ← Tất cả người chăm
  </Link>
);

export default function SitterDetail() {
  const { id } = useParams();
  const [attempt, setAttempt] = useState(0);
  const [data, setData] = useState(null);
  const key = `${id}:${attempt}`;

  useEffect(() => {
    let ignore = false;
    getSitter(id)
      .then((sitter) => !ignore && setData({ key, sitter }))
      .catch((error) => !ignore && setData({ key, error }));
    return () => {
      ignore = true;
    };
  }, [id, key]);

  if (data?.key !== key) return <PawLoader label="Đang tải hồ sơ…" />;

  if (data.error) {
    // 400: mã trên địa chỉ trang không đúng dạng
    const missing = data.error.status === 404 || data.error.status === 400;
    return (
      <EmptyState
        title={missing ? "Không tìm thấy người chăm này" : "Chưa tải được hồ sơ"}
        action={
          missing ? (
            BACK
          ) : (
            <button type="button" onClick={() => setAttempt((value) => value + 1)} className={button("pink")}>
              Thử lại
            </button>
          )
        }
      >
        {missing ? "Có thể người này đã tạm ngưng nhận bé." : data.error.message}
      </EmptyState>
    );
  }

  const { sitter } = data;

  return (
    <>
      {BACK}
      <div className="mt-6 flex flex-wrap items-center gap-5 rounded-[28px] border-2 border-cocoa bg-white p-6 shadow-soft">
        <Initial name={sitter.fullName} className="size-20 text-4xl" />
        <div className="min-w-0 flex-1 basis-56">
          <h1 className="text-3xl font-extrabold break-words sm:text-4xl">{sitter.fullName}</h1>
          <p className="font-bold text-cocoa/65">{formatPlace(sitter) || "Chưa ghi khu vực"}</p>
          <p className="mt-2 flex flex-wrap gap-2 text-sm font-extrabold">
            <span className="rounded-full bg-mint px-3 py-1">Đã duyệt</span>
            <span className="rounded-full bg-peach px-3 py-1">{sitter.experienceYears} năm kinh nghiệm</span>
          </p>
        </div>
        <div className="w-full text-center sm:w-auto">
          <Link href={`/sitters/${sitter.id}/book`} className={`${button("pink", "lg")} w-full`}>
            Đặt lịch
          </Link>
        </div>
      </div>

      {sitter.bio && (
        <section className="mt-8">
          <h2 className="text-2xl font-extrabold">Giới thiệu</h2>
          <p className="mt-2 break-words whitespace-pre-line text-cocoa/80">{sitter.bio}</p>
        </section>
      )}
      {sitter.certifications && (
        <section className="mt-8">
          <h2 className="text-2xl font-extrabold">Chứng chỉ, khóa học</h2>
          <p className="mt-2 break-words whitespace-pre-line text-cocoa/80">{sitter.certifications}</p>
        </section>
      )}

      <section className="mt-8">
        <h2 className="text-2xl font-extrabold">Dịch vụ và giá</h2>
        <ul className="mt-4 grid gap-4 sm:grid-cols-2">
          {sitter.services.map((service) => {
            const type = SERVICES[service.serviceType];
            const facts = [
              service.durationMinutes && `${service.durationMinutes} phút`,
              service.maxPetWeightKg && `Bé tối đa ${Number(service.maxPetWeightKg).toLocaleString("vi-VN")} kg`,
            ].filter(Boolean);
            return (
              <li key={`${service.serviceType}-${service.animalCategoryId}`} className={`${type.color} rounded-[28px] border-2 border-cocoa/15 p-5`}>
                <h3 className="text-xl font-extrabold">
                  {type.label} cho {service.animalCategoryName.toLowerCase()}
                </h3>
                <p className="mt-1">
                  <span className="text-2xl font-extrabold">{formatMoney(service.basePrice)}</span>
                  <span className="font-bold"> / {type.unit}</span>
                </p>
                {facts.length > 0 && <p className="text-sm font-bold">{facts.join(" · ")}</p>}
                {service.description && <p className="mt-3 text-sm break-words whitespace-pre-line">{service.description}</p>}
              </li>
            );
          })}
        </ul>
      </section>
    </>
  );
}
