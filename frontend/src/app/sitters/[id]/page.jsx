import { Suspense } from "react";
import SiteFooter from "@/components/layout/SiteFooter";
import SiteHeader from "@/components/layout/SiteHeader";
import { PawLoader } from "@/components/ui/States";
import SitterDetail from "../_components/SitterDetail";

export const metadata = { title: "Người chăm | PawMew" };

export default function SitterPage() {
  return (
    <>
      <SiteHeader />
      <main className="mx-auto w-full max-w-4xl px-5 py-12">
        <Suspense fallback={<PawLoader label="Đang tải hồ sơ…" />}>
          <SitterDetail />
        </Suspense>
      </main>
      <SiteFooter />
    </>
  );
}
