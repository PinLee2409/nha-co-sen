import SiteFooter from "@/components/layout/SiteFooter";
import SiteHeader from "@/components/layout/SiteHeader";
import BookingsView from "./_components/BookingsView";

export const metadata = { title: "Lịch của tôi | PawMew" };

export default function BookingsPage() {
  return (
    <>
      <SiteHeader />
      <main className="mx-auto w-full max-w-4xl px-5 py-10">
        <h1 className="text-4xl font-extrabold sm:text-5xl">Lịch của tôi</h1>
        <BookingsView />
      </main>
      <SiteFooter />
    </>
  );
}
