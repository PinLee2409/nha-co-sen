"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { Heart } from "@/components/art/Doodles";
import { Cat, CatFace, Dog, DogFace } from "@/components/art/Mascots";
import { button } from "@/components/ui/button";
import { EmptyState, PawLoader } from "@/components/ui/States";
import { getMe } from "@/lib/api/identity";
import { shortName } from "@/lib/names";
import { clearToken, useToken } from "@/lib/session";
import ProfileForm from "./ProfileForm";

const ROLES = { CUSTOMER: "Khách hàng", PET_SITTER: "Người chăm thú cưng", ADMIN: "Quản trị viên" };

export default function ProfileView() {
  const router = useRouter();
  const token = useToken();
  const [attempt, setAttempt] = useState(0);
  const [result, setResult] = useState(null);
  const [expired, setExpired] = useState(false);
  const key = `${token}:${attempt}`;

  useEffect(() => {
    if (!token) return;
    let ignore = false;
    getMe(token)
      .then((user) => !ignore && setResult({ key: `${token}:${attempt}`, user }))
      .catch((error) => {
        if (ignore) return;
        if (error.status === 401) {
          setExpired(true);
          clearToken();
        } else {
          setResult({ key: `${token}:${attempt}`, error: error.message });
        }
      });
    return () => {
      ignore = true;
    };
  }, [token, attempt]);

  if (token === null) {
    return (
      <EmptyState
        title={expired ? "Phiên đăng nhập đã hết hạn" : "Bạn chưa đăng nhập"}
        action={
          <Link href="/login" className={button("pink")}>
            Đăng nhập
          </Link>
        }
      >
        Đăng nhập để xem hồ sơ và các bé của bạn nha.
      </EmptyState>
    );
  }

  if (token === undefined || result?.key !== key) return <PawLoader label="Đang mở hồ sơ…" />;

  if (result.error) {
    return (
      <EmptyState
        title="Chưa tải được hồ sơ"
        art={<DogFace className="w-28" />}
        action={
          <button type="button" onClick={() => setAttempt((value) => value + 1)} className={button("pink")}>
            Thử lại
          </button>
        }
      >
        {result.error}
      </EmptyState>
    );
  }

  const { user } = result;
  const joined = new Date(user.createdAt).toLocaleDateString("vi-VN");

  function signOut() {
    router.push("/");
    clearToken();
  }

  return (
    <>
      <section className="relative overflow-hidden rounded-[28px] border-2 border-cocoa bg-lilac p-6 sm:p-8">
        <div className="flex flex-col items-center gap-5 text-center sm:flex-row sm:text-left">
          <span className="grid size-28 shrink-0 place-items-center rounded-full border-2 border-cocoa bg-cream">
            <CatFace className="w-20" />
          </span>
          <div className="min-w-0 flex-1">
            <h1 className="text-4xl font-extrabold break-words">Chào {shortName(user.fullName)}!</h1>
            <p className="mt-1">
              <span className="mr-2 inline-block rounded-full border-2 border-cocoa bg-white px-3 py-0.5 text-sm font-extrabold">
                {ROLES[user.role] ?? user.role}
              </span>
              Ở cùng PawMew từ {joined}
            </p>
          </div>
          <button type="button" onClick={signOut} className={button("white", "sm")}>
            Đăng xuất
          </button>
        </div>
        <Heart className="bob absolute top-4 right-6 w-9" />
      </section>

      <div className="mt-8 grid gap-8 lg:grid-cols-[1.3fr_0.7fr]">
        <ProfileForm
          key={user.id}
          user={user}
          token={token}
          onSaved={(saved) => setResult({ key, user: saved })}
        />
        <aside className="rounded-[28px] bg-mint">
          <EmptyState
            title="Các bé của bạn"
            art={
              <div aria-hidden="true" className="flex items-end">
                <Dog className="w-24" />
                <Cat sleepy fur="#fff" className="w-20" />
              </div>
            }
          >
            Phần thêm hồ sơ bé và xem lịch gửi đang được làm. Bạn quay lại sau nha.
          </EmptyState>
        </aside>
      </div>
    </>
  );
}
