import SiteFooter from "@/components/layout/SiteFooter";
import SiteHeader from "@/components/layout/SiteHeader";
import NotificationList from "./_components/NotificationList";

export const metadata = { title: "Thông báo | PawMew" };

export default function NotificationsPage() {
  return (
    <>
      <SiteHeader />
      <main className="mx-auto w-full max-w-3xl px-5 py-10">
        <h1 className="text-4xl font-extrabold sm:text-5xl">Thông báo</h1>
        <NotificationList />
      </main>
      <SiteFooter />
    </>
  );
}
