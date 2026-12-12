import SiteFooter from "@/components/layout/SiteFooter";
import SiteHeader from "@/components/layout/SiteHeader";
import EarningsView from "./_components/EarningsView";

export const metadata = { title: "Tiền công | PawMew" };

export default function EarningsPage() {
  return (
    <>
      <SiteHeader />
      <main className="mx-auto w-full max-w-3xl px-5 py-10">
        <EarningsView />
      </main>
      <SiteFooter />
    </>
  );
}
