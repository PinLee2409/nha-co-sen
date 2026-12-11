import { Suspense } from "react";
import SiteFooter from "@/components/layout/SiteFooter";
import SiteHeader from "@/components/layout/SiteHeader";
import { PawLoader } from "@/components/ui/States";
import SitterList from "./_components/SitterList";

export const metadata = { title: "Tìm người chăm | PawMew" };

export default function SittersPage() {
  return (
    <>
      <SiteHeader />
      <main className="mx-auto w-full max-w-6xl px-5 py-12">
        <h1 className="text-4xl font-extrabold sm:text-5xl">Tìm người chăm</h1>
        <p className="mt-3 max-w-xl text-lg text-cocoa/75">Người chăm ở đây đều đã được PawMew duyệt và đang nhận lịch.</p>
        {/* Bộ lọc đọc từ địa chỉ trang nên cần Suspense */}
        <Suspense fallback={<PawLoader label="Đang tìm người chăm…" />}>
          <SitterList />
        </Suspense>
      </main>
      <SiteFooter />
    </>
  );
}
