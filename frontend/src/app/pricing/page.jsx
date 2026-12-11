import Link from "next/link";
import SiteFooter from "@/components/layout/SiteFooter";
import SiteHeader from "@/components/layout/SiteHeader";
import PriceTable from "./_components/PriceTable";

export const metadata = { title: "Bảng giá | PawMew" };

export default function PricePage() {
  return (
    <>
      <SiteHeader />
      <main className="mx-auto w-full max-w-4xl px-5 py-12">
        <h1 className="text-4xl font-extrabold sm:text-5xl">Bảng giá</h1>
        <p className="mt-3 max-w-xl text-lg text-cocoa/75">
          Giá do từng người chăm tự đặt. Bảng dưới là mức thấp nhất của những người chăm đã được duyệt.
        </p>
        <PriceTable />
        <p className="mt-6 text-center">
          <Link href="/services" className="font-extrabold underline underline-offset-4">
            Xem từng dịch vụ gồm những gì
          </Link>
        </p>
      </main>
      <SiteFooter />
    </>
  );
}
