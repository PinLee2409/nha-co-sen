"use client";

import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import RequireUser from "@/components/auth/RequireUser";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import { EmptyState, PawLoader } from "@/components/ui/States";
import { approveSitter, listSitterApplications, rejectSitter } from "@/lib/api/identity";
import { adminSession } from "@/lib/session";
import { KYC } from "@/lib/sitter";
import ApplicationCard from "./ApplicationCard";

const TABS = ["PENDING", "VERIFIED", "REJECTED"];

function ToAdminLogin() {
  const router = useRouter();
  useEffect(() => {
    // Next giữ trang này ở dạng ẩn; lúc hiện lại có thể đã đăng nhập rồi
    if (!adminSession.hasToken()) router.replace("/admin/login");
  }, [router]);
  return <PawLoader label="Đang chuyển tới trang đăng nhập…" />;
}

function signOut() {
  adminSession.clearToken();
}

function Dashboard({ token }) {
  const [attempt, setAttempt] = useState(0);
  const [data, setData] = useState(null);
  const [tab, setTab] = useState("PENDING");
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;
    listSitterApplications(token)
      .then((items) => !ignore && setData({ attempt, items }))
      .catch((failure) => !ignore && setData({ attempt, error: failure.message }));
    return () => {
      ignore = true;
    };
  }, [token, attempt]);

  if (data?.attempt !== attempt) return <PawLoader label="Đang tải hồ sơ…" />;

  const reload = () => {
    setNotice("");
    setError("");
    setAttempt((value) => value + 1);
  };

  if (data.error) {
    return (
      <EmptyState
        title="Chưa tải được danh sách hồ sơ"
        action={
          <button type="button" onClick={reload} className={button("pink")}>
            Thử lại
          </button>
        }
      >
        {data.error}
      </EmptyState>
    );
  }

  // reason = null là duyệt, có chữ là từ chối hoặc thu hồi
  async function review(application, reason) {
    setNotice("");
    setError("");
    try {
      const next = reason === null ? await approveSitter(token, application.userId) : await rejectSitter(token, application.userId, reason);
      setData((current) => ({ ...current, items: current.items.map((item) => (item.userId === next.userId ? next : item)) }));
      setNotice(`${reason === null ? "Đã duyệt" : "Đã từ chối"} hồ sơ của ${next.fullName}.`);
    } catch (failure) {
      setError(failure.message);
    }
  }

  const shown = data.items.filter((item) => item.kycStatus === tab);

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-4xl font-extrabold">Duyệt người chăm</h1>
        <div className="flex gap-2">
          <button type="button" onClick={reload} className={button("white", "sm")}>
            Tải lại
          </button>
          <button type="button" onClick={signOut} className={button("white", "sm")}>
            Đăng xuất
          </button>
        </div>
      </div>

      <div className="mt-6 grid grid-cols-3 gap-3">
        {TABS.map((status) => (
          <button
            key={status}
            type="button"
            onClick={() => setTab(status)}
            aria-pressed={tab === status}
            className={`cursor-pointer rounded-[20px] border-2 p-4 text-left ${tab === status ? `${KYC[status].color} border-cocoa shadow-pop` : "border-cocoa/15 bg-white"}`}
          >
            <span className="block text-4xl font-extrabold">{data.items.filter((item) => item.kycStatus === status).length}</span>
            <span className="text-sm font-extrabold">{KYC[status].label}</span>
          </button>
        ))}
      </div>

      <div aria-live="polite">{notice && <p className="mt-5 rounded-2xl bg-mint px-4 py-3 text-sm font-extrabold">{notice}</p>}</div>
      {error && (
        <div className="mt-5">
          <FormError message={error} />
        </div>
      )}

      {shown.length === 0 ? (
        <EmptyState title="Không có hồ sơ nào">
          {tab === "PENDING" ? "Chưa có ai đang chờ duyệt." : "Mục này đang trống."}
        </EmptyState>
      ) : (
        <ul className="mt-5 space-y-5">
          {shown.map((application) => (
            <li key={application.userId}>
              <ApplicationCard application={application} onReview={review} />
            </li>
          ))}
        </ul>
      )}
    </>
  );
}

export default function AdminView() {
  return (
    <RequireUser session={adminSession} signedOut={<ToAdminLogin />}>
      {({ user, token }) =>
        // API vẫn tự kiểm tra quyền; đây chỉ để không hiện trang rỗng
        user.role === "ADMIN" ? (
          <Dashboard key={token} token={token} />
        ) : (
          <EmptyState
            title="Tài khoản này không còn quyền quản trị"
            action={
              <button type="button" onClick={signOut} className={button("pink")}>
                Đăng xuất
              </button>
            }
          >
            Đăng nhập bằng tài khoản khác để tiếp tục.
          </EmptyState>
        )
      }
    </RequireUser>
  );
}
