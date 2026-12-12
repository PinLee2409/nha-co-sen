"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useCallback, useEffect, useMemo, useState } from "react";
import RequireUser from "@/components/auth/RequireUser";
import Icon from "@/components/ui/Icon";
import { getAdminBookingSummary } from "@/lib/api/booking";
import { listSitterApplications } from "@/lib/api/identity";
import { getAdminPaymentSummary } from "@/lib/api/payment";
import { adminSession } from "@/lib/session";
import { AdminContext } from "./adminContext";
import Sidebar, { SECTIONS } from "./Sidebar";
import ToAdminLogin from "./ToAdminLogin";
import { adminButton, Empty } from "./ui";
import { useResource } from "./useResource";

const openDialog = (node) => {
  if (node && !node.open) node.showModal();
};

function Workspace({ user, token, children }) {
  const pathname = usePathname();
  const [menu, setMenu] = useState(false);
  const [notice, setNotice] = useState("");

  // Số liệu dùng chung cho menu và các trang, mỗi service tải riêng nên một bên hỏng không kéo theo bên kia
  const sitters = useResource(useCallback(() => listSitterApplications(token), [token]), pathname);
  const bookings = useResource(useCallback(() => getAdminBookingSummary(token), [token]), pathname);
  const money = useResource(useCallback(() => getAdminPaymentSummary(token), [token]), pathname);

  const { reload: reloadSitters } = sitters;
  const { reload: reloadBookings } = bookings;
  const { reload: reloadMoney } = money;
  const refresh = useCallback(() => {
    reloadSitters();
    reloadBookings();
    reloadMoney();
  }, [reloadSitters, reloadBookings, reloadMoney]);

  useEffect(() => {
    if (!notice) return;
    const timer = setTimeout(() => setNotice(""), 4000);
    return () => clearTimeout(timer);
  }, [notice]);

  const counts = {
    bookings: bookings.data?.needsAttention,
    sitters: sitters.data?.filter((sitter) => sitter.kycStatus === "PENDING").length,
    refunds: money.data?.refunds.count,
    payouts: money.data?.payouts.count,
  };
  const current = SECTIONS.flatMap((section) => section.items).find((item) => item.href === pathname);

  const context = useMemo(
    () => ({ user, token, sitters, bookings, money, refresh, notify: setNotice }),
    [user, token, sitters, bookings, money, refresh],
  );

  return (
    <AdminContext value={context}>
      <div className="flex min-h-dvh">
        <aside className="sticky top-0 hidden h-dvh w-60 shrink-0 overflow-y-auto bg-stone-900 lg:block">
          <Sidebar counts={counts} />
        </aside>

        <div className="flex min-w-0 flex-1 flex-col">
          <header className="sticky top-0 z-10 flex h-14 items-center gap-3 border-b border-stone-200 bg-white px-4 lg:px-6">
            <button type="button" onClick={() => setMenu(true)} aria-label="Mở menu quản trị" className="grid size-9 cursor-pointer place-items-center rounded-md border border-stone-300 lg:hidden">
              <Icon name="menu" className="size-5" />
            </button>
            <p className="min-w-0 flex-1 truncate">
              <span className="text-stone-400">Quản trị / </span>
              <span className="font-bold">{current?.label}</span>
            </p>
            <Link href="/" className={adminButton()}>
              <Icon name="home" className="size-4" />
              <span className="hidden sm:inline">Xem trang chủ</span>
            </Link>
          </header>
          <main className="w-full max-w-7xl flex-1 p-4 lg:p-6">{children}</main>
        </div>
      </div>

      {menu && (
        <dialog
          ref={openDialog}
          onClose={() => setMenu(false)}
          onClick={(event) => event.target === event.currentTarget && setMenu(false)}
          aria-label="Menu quản trị"
          className="m-0 h-dvh max-h-none w-64 max-w-[85vw] bg-stone-900 p-0 text-sm backdrop:bg-stone-900/50 lg:hidden"
        >
          <Sidebar counts={counts} onNavigate={() => setMenu(false)} />
        </dialog>
      )}

      <div aria-live="polite" className="pointer-events-none fixed right-4 bottom-4 left-4 z-20 flex justify-end">
        {notice && (
          <p className="page-enter flex items-center gap-2 rounded-md bg-stone-900 px-4 py-3 font-bold text-white shadow-lg">
            <Icon name="check" className="size-4 text-emerald-400" />
            {notice}
          </p>
        )}
      </div>
    </AdminContext>
  );
}

// Khung chung của các trang quản trị: kiểm tra đăng nhập một lần, menu dọc bên trái
export default function AdminShell({ children }) {
  return (
    <div className="admin flex-1 bg-stone-100 text-sm text-stone-900">
      <RequireUser session={adminSession} signedOut={<ToAdminLogin />}>
        {({ user, token }) =>
          // API vẫn tự kiểm tra quyền; đây chỉ để không hiện trang rỗng
          user.role === "ADMIN" ? (
            <Workspace key={token} user={user} token={token}>
              {children}
            </Workspace>
          ) : (
            <Empty title="Tài khoản này không có quyền quản trị">
              <button type="button" onClick={() => adminSession.clearToken()} className={adminButton("primary")}>
                Đăng xuất
              </button>
            </Empty>
          )
        }
      </RequireUser>
    </div>
  );
}
