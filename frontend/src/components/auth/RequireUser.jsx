"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { DogFace } from "@/components/art/Mascots";
import { button } from "@/components/ui/button";
import { EmptyState, PawLoader } from "@/components/ui/States";
import { getMe } from "@/lib/api/identity";
import { userSession } from "@/lib/session";

// Chỉ hiện nội dung khi đã đăng nhập. Đây là chỗ duy nhất quyết định phiên còn hay hết.
// session: phiên người dùng hay phiên quản trị. signedOut: thay cho lời mời đăng nhập mặc định.
export default function RequireUser({ message, session = userSession, signedOut, children }) {
  const { useToken, clearToken } = session;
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
  }, [token, attempt, clearToken]);

  if (token === null) {
    if (signedOut) return signedOut;
    return (
      <EmptyState
        title={expired ? "Phiên đăng nhập đã hết hạn" : "Bạn chưa đăng nhập"}
        action={
          <Link href="/login" className={button("pink")}>
            Đăng nhập
          </Link>
        }
      >
        {message}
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

  return children({ user: result.user, token, setUser: (user) => setResult({ key, user }) });
}
