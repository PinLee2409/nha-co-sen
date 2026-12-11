import Link from "next/link";
import { Bone, Cloud, Heart, Paw } from "@/components/art/Doodles";
import { Cat, Dog } from "@/components/art/Mascots";
import { button } from "@/components/ui/button";
import QuickBooking from "./QuickBooking";

// Phòng nghỉ của bé: cửa sổ vòm, đệm nằm, hai mascot và sticker bay
function HeroScene() {
  return (
    <div role="img" aria-label="Cún và mèo đang chơi trong phòng nghỉ PawMew" className="relative mx-auto aspect-[10/9] w-full max-w-lg">
      <div className="absolute inset-x-[6%] top-0 bottom-[8%] overflow-hidden rounded-t-full rounded-b-[48px] border-2 border-cocoa bg-lilac">
        <div className="absolute inset-x-[18%] top-[10%] h-[44%] overflow-hidden rounded-t-full rounded-b-2xl border-[6px] border-white bg-[#bfe6f5]">
          <Cloud className="bob-slow absolute top-[28%] left-[8%] w-20" />
          <Cloud className="bob absolute top-[56%] right-[6%] w-16" />
          <div className="absolute inset-y-0 left-1/2 w-1.5 -translate-x-1/2 bg-white" />
        </div>
        <div className="absolute inset-x-0 bottom-0 h-[30%] bg-peach" />
      </div>
      <div className="absolute inset-x-[12%] bottom-[5%] h-[13%] rounded-[50%] border-2 border-cocoa bg-pink" />
      <Dog className="absolute bottom-[10%] left-[17%] w-[38%]" />
      <Cat className="absolute right-[16%] bottom-[10%] w-[33%]" fur="#ffb47a" />
      <div className="bob absolute top-[30%] -left-1 rounded-[24px] rounded-br-none border-2 border-cocoa bg-white px-4 py-2 font-display text-lg leading-tight font-bold shadow-soft">
        Ở đây vui lắm,
        <br />
        sen đừng lo!
      </div>
      <Heart className="bob-slow absolute top-[12%] right-[6%] w-12" />
      <Bone className="bob absolute right-0 bottom-[30%] w-16 rotate-[-18deg]" />
      <span className="bob-slow absolute bottom-[2%] left-[2%] grid size-14 place-items-center rounded-full border-2 border-cocoa bg-mint">
        <Paw className="size-8 -rotate-12" />
      </span>
    </div>
  );
}

export default function Hero() {
  return (
    <section className="relative overflow-hidden">
      <div aria-hidden="true" className="absolute -top-24 -left-32 size-96 rounded-[45%_55%_60%_40%] bg-peach/50" />
      <div className="relative mx-auto grid max-w-6xl items-center gap-10 px-5 pt-10 lg:grid-cols-[1.05fr_0.95fr] lg:pt-14">
        <div>
          <p className="inline-flex -rotate-2 items-center gap-2 rounded-full border-2 border-cocoa bg-mint px-4 py-1.5 text-sm font-extrabold">
            <Paw className="size-4" /> Khách sạn và trông giữ chó mèo
          </p>
          <h1 className="mt-5 text-5xl leading-[1.08] font-extrabold text-balance sm:text-6xl xl:text-7xl">
            Bạn đi xa, <span className="relative inline-block">
              PawMew
              <svg viewBox="0 0 200 20" preserveAspectRatio="none" aria-hidden="true" className="absolute -bottom-1 left-0 h-3 w-full">
                <path d="M4 14Q60 2 100 10t96-2" fill="none" stroke="#ffb7c5" strokeWidth="8" strokeLinecap="round" />
              </svg>
            </span>{" "}
            chăm bé nha!
          </h1>
          <p className="mt-6 max-w-xl text-lg text-cocoa/80">
            An tâm về quê, thoải mái du lịch. PawMew sẽ thay bạn yêu thương, chăm sóc và đồng hành cùng các bé thú cưng mỗi ngày.
          </p>
          <div className="mt-8 flex flex-wrap gap-3">
            <Link href="/#dat-lich" className={button("pink", "lg")}>
              Đặt lịch gửi bé
            </Link>
            <Link href="/#dich-vu" className={button("white", "lg")}>
              Khám phá dịch vụ
            </Link>
          </div>
        </div>
        <HeroScene />
      </div>
      <div className="relative mx-auto mt-10 max-w-6xl px-5">
        <QuickBooking />
      </div>
    </section>
  );
}
