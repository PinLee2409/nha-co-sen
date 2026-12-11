import { Suspense } from "react";
import SiteFooter from "@/components/layout/SiteFooter";
import SiteHeader from "@/components/layout/SiteHeader";
import { PawLoader } from "@/components/ui/States";
import BookingForm from "../../_components/BookingForm";

export const metadata = { title: "Đặt lịch | PawMew" };

export default function BookPage() {
  return (
    <>
      <SiteHeader />
      <main className="mx-auto w-full max-w-2xl px-5 py-12">
        <Suspense fallback={<PawLoader />}>
          <BookingForm />
        </Suspense>
      </main>
      <SiteFooter />
    </>
  );
}
