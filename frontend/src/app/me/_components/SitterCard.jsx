"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { button } from "@/components/ui/button";
import { getMySitter } from "@/lib/api/identity";
import { KYC } from "@/lib/sitter";

export default function SitterCard({ token, user }) {
  const isSitter = user.role === "PET_SITTER";
  const [result, setResult] = useState(null);

  useEffect(() => {
    if (!isSitter) return;
    let ignore = false;
    getMySitter(token)
      .then((profile) => !ignore && setResult({ profile }))
      .catch((error) => !ignore && setResult({ error: error.message }));
    return () => {
      ignore = true;
    };
  }, [token, isSitter]);

  const status = KYC[result?.profile?.kycStatus];

  return (
    <section className="mt-8 flex flex-wrap items-center justify-between gap-4 rounded-[28px] border-2 border-cocoa/15 bg-white p-6 shadow-soft sm:p-8">
      <div className="max-w-xl">
        <div className="flex flex-wrap items-center gap-3">
          <h2 className="text-2xl font-extrabold">{isSitter ? "Hồ sơ người chăm" : "Trở thành người chăm bé"}</h2>
          {status && <span className={`${status.color} rounded-full border-2 border-cocoa px-3 py-0.5 text-sm font-extrabold`}>{status.label}</span>}
        </div>
        <p className="mt-1 text-cocoa/75">
          {isSitter
            ? (result?.error ?? status?.note ?? "Đang xem trạng thái hồ sơ…")
            : "Bạn yêu chó mèo và có chỗ cho bé ở? Gửi hồ sơ để nhận chăm bé cùng PawMew."}
        </p>
        {result?.profile?.kycStatus === "REJECTED" && result.profile.kycRejectionReason && (
          <p className="mt-2 rounded-2xl bg-pink/30 px-4 py-2 text-sm font-bold break-words">Lý do: {result.profile.kycRejectionReason}</p>
        )}
      </div>
      <Link href="/me/sitter" className={button(isSitter ? "white" : "pink")}>
        {isSitter ? "Hồ sơ và dịch vụ" : "Đăng ký làm người chăm"}
      </Link>
    </section>
  );
}
