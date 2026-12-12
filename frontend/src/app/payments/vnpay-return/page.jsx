import { Suspense } from "react";
import SiteFooter from "@/components/layout/SiteFooter";
import SiteHeader from "@/components/layout/SiteHeader";
import { PawLoader } from "@/components/ui/States";
import PaymentResult from "./_components/PaymentResult";

export const metadata = { title: "Kết quả thanh toán | PawMew" };

export default function VnpayReturnPage() {
  return (
    <>
      <SiteHeader />
      <main className="mx-auto w-full max-w-3xl px-5 py-10">
        <h1 className="text-4xl font-extrabold sm:text-5xl">Kết quả thanh toán</h1>
        {/* Kết quả VNPay nằm trong địa chỉ trang nên cần Suspense */}
        <Suspense fallback={<PawLoader label="Đang kiểm tra thanh toán…" />}>
          <PaymentResult />
        </Suspense>
      </main>
      <SiteFooter />
    </>
  );
}
