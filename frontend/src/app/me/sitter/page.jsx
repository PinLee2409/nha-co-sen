import SiteFooter from "@/components/layout/SiteFooter";
import SiteHeader from "@/components/layout/SiteHeader";
import SitterView from "./_components/SitterView";

export const metadata = { title: "Hồ sơ người chăm | PawMew" };

export default function SitterPage() {
  return (
    <>
      <SiteHeader />
      <main className="mx-auto w-full max-w-3xl px-5 py-10">
        <SitterView />
      </main>
      <SiteFooter />
    </>
  );
}
