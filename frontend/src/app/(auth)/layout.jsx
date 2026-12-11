import { Bone, Heart, Paw } from "@/components/art/Doodles";
import { Cat, Dog } from "@/components/art/Mascots";
import Logo from "@/components/layout/Logo";
import PetTag, { TagProvider } from "./_components/PetTag";

export default function AuthLayout({ children }) {
  return (
    <TagProvider>
      <div className="grid flex-1 grid-rows-[auto_1fr] lg:grid-cols-[5fr_6fr] lg:grid-rows-1">
        <aside className="relative flex flex-col overflow-hidden rounded-b-[40px] border-b-2 border-cocoa bg-peach pb-3 lg:rounded-none lg:rounded-r-[56px] lg:border-r-2 lg:border-b-0 lg:pb-0">
          <div className="px-5 pt-4 lg:px-10 lg:pt-8">
            <Logo />
          </div>
          <PetTag />
          <p className="hidden px-10 pt-6 text-center font-display text-4xl leading-tight font-extrabold lg:block">
            Bạn đi xa,
            <br />
            PawMew chăm bé nha!
          </p>
          <div aria-hidden="true" className="relative mt-auto hidden items-end justify-center lg:flex">
            <Dog className="w-40" />
            <Cat className="w-32" fur="#dcd0ff" />
            <Heart className="bob absolute top-2 left-[16%] w-10" />
            <Bone className="bob-slow absolute right-[12%] bottom-16 w-16 -rotate-12" />
            <Paw className="bob absolute bottom-6 left-[12%] size-9 -rotate-12 text-cocoa/30" />
          </div>
        </aside>
        <main className="flex items-start justify-center px-5 py-8 lg:items-center lg:py-10">
          <div className="w-full max-w-md rounded-[28px] border-2 border-cocoa/15 bg-white p-6 shadow-soft sm:p-8">{children}</div>
        </main>
      </div>
    </TagProvider>
  );
}
