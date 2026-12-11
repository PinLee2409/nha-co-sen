"use client";

import { useRouter } from "next/navigation";
import RequireUser from "@/components/auth/RequireUser";
import { Heart } from "@/components/art/Doodles";
import { CatFace } from "@/components/art/Mascots";
import { button } from "@/components/ui/button";
import { shortName } from "@/lib/names";
import { clearToken } from "@/lib/session";
import MyPets from "./MyPets";
import ProfileForm from "./ProfileForm";
import SitterCard from "./SitterCard";

const ROLES = { CUSTOMER: "Khách hàng", PET_SITTER: "Người chăm thú cưng", ADMIN: "Quản trị viên" };

export default function ProfileView() {
  const router = useRouter();

  function signOut() {
    router.push("/");
    clearToken();
  }

  return (
    <RequireUser message="Đăng nhập để xem hồ sơ và các bé của bạn nha.">
      {({ user, token, setUser }) => (
        <>
          <section className="relative overflow-hidden rounded-[28px] border-2 border-cocoa bg-lilac p-6 sm:p-8">
            <div className="flex flex-col items-center gap-5 text-center sm:flex-row sm:text-left">
              <span className="grid size-28 shrink-0 place-items-center rounded-full border-2 border-cocoa bg-cream">
                <CatFace className="w-20" />
              </span>
              <div className="min-w-0 flex-1">
                <h1 className="text-4xl font-extrabold break-words">Chào {shortName(user.fullName)}!</h1>
                <p className="mt-1">
                  <span className="mr-2 inline-block rounded-full border-2 border-cocoa bg-white px-3 py-0.5 text-sm font-extrabold">
                    {ROLES[user.role] ?? user.role}
                  </span>
                  Ở cùng PawMew từ {new Date(user.createdAt).toLocaleDateString("vi-VN")}
                </p>
              </div>
              <button type="button" onClick={signOut} className={button("white", "sm")}>
                Đăng xuất
              </button>
            </div>
            <Heart className="bob absolute top-4 right-6 w-9" />
          </section>

          <MyPets token={token} />

          <SitterCard token={token} user={user} />

          <div className="mt-8 max-w-2xl">
            <ProfileForm key={user.id} user={user} token={token} onSaved={setUser} />
          </div>
        </>
      )}
    </RequireUser>
  );
}
