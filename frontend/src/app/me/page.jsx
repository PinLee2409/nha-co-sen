import SiteFooter from "@/components/layout/SiteFooter";
import SiteHeader from "@/components/layout/SiteHeader";
import ProfileView from "./_components/ProfileView";

export const metadata = { title: "Hồ sơ của tôi | PawMew" };

export default function MePage() {
  return (
    <>
      <SiteHeader />
      <main className="mx-auto w-full max-w-6xl px-5 py-10">
        <ProfileView />
      </main>
      <SiteFooter />
    </>
  );
}
