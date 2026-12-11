import Link from "next/link";
import { Bone, Heart, Wave } from "@/components/art/Doodles";
import { Cat, Dog } from "@/components/art/Mascots";
import Icon from "@/components/ui/Icon";
import { button } from "@/components/ui/button";
import { formatPrice, ROOMS } from "@/lib/mock/home";
import SectionTitle from "./SectionTitle";

// Cảnh trong phòng, nhìn qua khung cửa vòm
function RoomArt({ kind }) {
  return (
    <div aria-hidden="true" className="relative h-56 overflow-hidden rounded-t-[999px] rounded-b-3xl border-2 border-cocoa bg-cream">
      {kind !== "standard" && kind !== "yard" && (
        <div className="absolute top-7 left-1/2 h-16 w-16 -translate-x-1/2 rounded-t-full border-4 border-white bg-[#bfe6f5]" />
      )}
      {kind === "yard" && <div className="absolute inset-0 bg-[#d9f0fb]" />}
      <div className={`absolute inset-x-0 bottom-0 ${kind === "yard" ? "h-[34%] rounded-t-[50%] bg-mint" : "h-[26%] bg-peach"}`} />

      {kind === "standard" && (
        <>
          <div className="absolute bottom-4 left-1/2 h-9 w-36 -translate-x-1/2 rounded-[50%] border-2 border-cocoa bg-pink" />
          <Cat sleepy className="absolute bottom-7 left-1/2 w-24 -translate-x-1/2" />
          <Heart className="bob absolute top-14 right-8 w-7" />
        </>
      )}
      {kind === "comfort" && (
        <>
          <div className="absolute bottom-4 left-1/2 h-9 w-44 -translate-x-1/2 rounded-[50%] border-2 border-cocoa bg-mint" />
          <Dog className="absolute bottom-7 left-[22%] w-24" />
          <Bone className="absolute right-5 bottom-6 w-12 rotate-12" />
        </>
      )}
      {kind === "vip" && (
        <>
          <div className="absolute right-6 bottom-4 h-24 w-3 rounded bg-[#c99a7b]" />
          <div className="absolute right-2 bottom-28 h-4 w-16 rounded-full border-2 border-cocoa bg-lilac" />
          <Cat className="absolute right-0 bottom-31 w-16" fur="#fff" />
          <Dog className="absolute bottom-5 left-[18%] w-28" fur="#ffd3b6" ear="#a8735a" />
          <svg viewBox="0 0 40 28" className="bob absolute top-3 left-1/2 w-12 -translate-x-1/2">
            <path d="M4 24L2 6l10 8 8-12 8 12 10-8-2 18z" fill="#ffd966" stroke="#49362f" strokeWidth="2.5" strokeLinejoin="round" />
          </svg>
        </>
      )}
      {kind === "yard" && (
        <>
          <Dog className="absolute bottom-4 left-[12%] w-24" />
          <Cat className="absolute right-[12%] bottom-4 w-20" fur="#ffb47a" />
          <span className="bob absolute bottom-5 left-1/2 size-8 -translate-x-1/2 rounded-full border-2 border-cocoa bg-pink" />
        </>
      )}
    </div>
  );
}

export default function Rooms() {
  return (
    <section id="bang-gia">
      <Wave color="#fff" />
      <div className="bg-white">
        <div className="mx-auto max-w-6xl px-5 py-14">
          <SectionTitle title="Chọn tổ cho bé" center>
            Giá tham khảo mỗi đêm. Khu vui chơi miễn phí cho bé đang lưu trú.
          </SectionTitle>
          <ul className="mt-12 grid gap-x-6 gap-y-10 sm:grid-cols-2 lg:grid-cols-4">
            {ROOMS.map((room, index) => (
              <li key={room.id} className={`reveal ${index % 2 ? "lg:mt-10" : ""}`}>
                <article className={`${room.color} flex h-full flex-col rounded-t-[999px] rounded-b-[28px] p-3 pb-5 transition-[translate,box-shadow] duration-300 hover:-translate-y-2 hover:shadow-soft`}>
                  <RoomArt kind={room.id} />
                  <div className="flex flex-1 flex-col px-2 pt-4">
                    <h3 className="text-2xl font-extrabold">{room.name}</h3>
                    <p className="text-sm font-bold">Sức chứa: {room.capacity}</p>
                    <ul className="mt-3 space-y-1">
                      {room.amenities.map((item) => (
                        <li key={item} className="flex gap-2 text-sm">
                          <Icon name="check" className="mt-0.5 size-4 shrink-0" />
                          {item}
                        </li>
                      ))}
                    </ul>
                    <p className="mt-auto pt-4 font-display text-2xl font-extrabold">
                      {formatPrice(room.price)}
                      {room.price > 0 && <span className="text-sm font-bold"> /đêm</span>}
                    </p>
                    <Link href="/#dat-lich" className={`${button("white", "sm")} mt-2`}>
                      {room.price > 0 ? "Đặt phòng" : "Gửi bé vào chơi"}
                    </Link>
                  </div>
                </article>
              </li>
            ))}
          </ul>
        </div>
      </div>
      <Wave color="#fff" flip />
    </section>
  );
}
