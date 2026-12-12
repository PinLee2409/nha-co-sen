"use client";

import Link from "next/link";
import { useCallback, useState } from "react";
import RequireUser from "@/components/auth/RequireUser";
import { LoadError, PawLoader } from "@/components/ui/States";
import { getMySitter } from "@/lib/api/identity";
import { KYC } from "@/lib/sitter";
import { useLoad } from "@/lib/useLoad";
import SitterForm from "./SitterForm";
import SitterServices from "./SitterServices";

function Sitter({ token, user }) {
  // 404 là chưa đăng ký: coi như hồ sơ trống
  const load = useCallback(
    () =>
      getMySitter(token).catch((error) => {
        if (error.status === 404) return null;
        throw error;
      }),
    [token],
  );
  const { loading, data: profile, error, reload, setData } = useLoad(load);
  const [notice, setNotice] = useState("");

  if (loading) return <PawLoader label="Đang mở hồ sơ người chăm…" />;
  if (error) return <LoadError title="Chưa tải được hồ sơ người chăm" message={error.message} onRetry={reload} />;

  const status = KYC[profile?.kycStatus];

  function saved(next) {
    const sent = next.kycStatus === "PENDING" && profile?.kycStatus !== "PENDING";
    setData(() => next);
    setNotice(sent ? "Đã gửi hồ sơ, bạn chờ duyệt nha." : "Đã lưu thay đổi.");
  }

  return (
    <>
      <Link href="/me" className="font-extrabold underline-offset-4 hover:underline">
        ← Hồ sơ của tôi
      </Link>
      <h1 className="mt-3 text-4xl font-extrabold">{profile ? "Hồ sơ người chăm" : "Đăng ký làm người chăm"}</h1>

      {status ? (
        <div className={`${status.color} mt-5 rounded-[28px] border-2 border-cocoa px-5 py-4`}>
          <p className="text-lg font-extrabold">{status.label}</p>
          <p className="font-bold">{status.note}</p>
          {profile.kycStatus === "REJECTED" && profile.kycRejectionReason && (
            <p className="mt-2 break-words">Lý do: {profile.kycRejectionReason}</p>
          )}
        </div>
      ) : (
        <p className="mt-2 text-cocoa/75">Kể cho PawMew nghe về bạn. Quản trị viên sẽ xem hồ sơ trước khi duyệt.</p>
      )}

      {!user.phone && (
        <p className="mt-4 rounded-2xl bg-lilac px-4 py-3 text-sm font-bold">
          Bạn chưa có số điện thoại. Thêm ở <Link href="/me" className="underline">hồ sơ của tôi</Link> để PawMew liên hệ được.
        </p>
      )}

      <div aria-live="polite">{notice && <p className="mt-4 rounded-2xl bg-mint px-4 py-3 text-sm font-extrabold">{notice}</p>}</div>

      {profile && (
        <>
          <Link href="/me/sitter/earnings" className="mt-5 flex items-center justify-between gap-3 rounded-[28px] border-2 border-cocoa bg-white px-5 py-4 font-extrabold shadow-pop hover:bg-peach">
            <span>Tiền công và tài khoản nhận tiền</span>
            <span aria-hidden="true">→</span>
          </Link>
          <SitterServices token={token} verified={profile.kycStatus === "VERIFIED"} />
          <h2 className="mt-10 text-2xl font-extrabold">Thông tin hồ sơ</h2>
        </>
      )}

      <SitterForm key={profile ? "edit" : "new"} profile={profile} token={token} onSaved={saved} onChange={() => setNotice("")} />
    </>
  );
}

export default function SitterView() {
  return (
    <RequireUser message="Đăng nhập để đăng ký làm người chăm nha.">
      {({ user, token }) => <Sitter key={token} user={user} token={token} />}
    </RequireUser>
  );
}
