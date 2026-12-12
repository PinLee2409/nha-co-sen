"use client";

import { useRouter } from "next/navigation";
import { useEffect } from "react";
import { PawLoader } from "@/components/ui/States";
import { adminSession } from "@/lib/session";

export default function ToAdminLogin() {
  const router = useRouter();
  useEffect(() => {
    // Next giữ trang này ở dạng ẩn; lúc hiện lại có thể đã đăng nhập rồi
    if (!adminSession.hasToken()) router.replace("/admin/login");
  }, [router]);
  return <PawLoader label="Đang chuyển tới trang đăng nhập…" />;
}
