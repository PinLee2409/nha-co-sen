import { Bone, Heart, Paw } from "@/components/art/Doodles";
import { Cat, CatFace, Dog, DogFace } from "@/components/art/Mascots";
import { GALLERY } from "@/lib/mock/home";
import SectionTitle from "./SectionTitle";

const SCENES = {
  eat: (
    <>
      <CatFace fur="#fff" className="absolute bottom-[22%] left-1/2 w-[62%] -translate-x-1/2" />
      <span className="absolute bottom-[8%] left-1/2 h-[22%] w-[52%] -translate-x-1/2 rounded-t-md rounded-b-[50%] border-2 border-cocoa bg-pink" />
    </>
  ),
  play: (
    <>
      <Dog className="absolute bottom-2 left-[8%] w-[56%]" />
      <span className="absolute top-[22%] right-[12%] size-14 rounded-full border-2 border-cocoa bg-pink" />
    </>
  ),
  sleep: (
    <>
      <span className="absolute bottom-[10%] left-1/2 h-[26%] w-[82%] -translate-x-1/2 rounded-[50%] border-2 border-cocoa bg-peach" />
      <CatFace sleepy fur="#ffb47a" className="absolute bottom-[18%] left-1/2 w-[60%] -translate-x-1/2" />
      <span className="bob absolute top-3 right-6 font-display text-3xl font-extrabold">Zz</span>
    </>
  ),
  bath: (
    <>
      <DogFace fur="#ffd3b6" ear="#a8735a" className="absolute top-[12%] left-1/2 w-[60%] -translate-x-1/2" />
      <span className="absolute inset-x-[12%] bottom-[8%] h-[32%] rounded-t-md rounded-b-[40px] border-2 border-cocoa bg-white" />
      {["left-[14%] size-9", "left-[34%] size-6", "right-[16%] size-11"].map((spot) => (
        <span key={spot} className={`bob absolute bottom-[34%] ${spot} rounded-full border-2 border-cocoa bg-[#dff3ff]`} />
      ))}
    </>
  ),
  cuddle: (
    <>
      <Cat sleepy fur="#dcd0ff" className="absolute bottom-2 left-1/2 w-[58%] -translate-x-1/2" />
      <Heart className="bob absolute top-5 left-6 w-10" />
      <Heart className="bob-slow absolute top-10 right-6 w-7" />
    </>
  ),
  friends: (
    <>
      <Dog className="absolute bottom-2 left-[3%] w-[52%]" fur="#fff" />
      <Cat className="absolute right-[3%] bottom-2 w-[46%]" />
      <Bone className="absolute top-5 left-1/2 w-14 -translate-x-1/2 -rotate-12" />
    </>
  ),
};

export default function Gallery() {
  return (
    <section className="mx-auto max-w-6xl px-5 py-16">
      <SectionTitle title="Nhật ký của các bé">Một ngày ở PawMew: ăn, chơi, ngủ và được cưng.</SectionTitle>
      <ul className="mt-10 grid grid-cols-2 gap-4 md:grid-cols-3 md:gap-8">
        {GALLERY.map((photo, index) => (
          <li key={photo.id} className="reveal">
            <figure
              className={`relative rounded-md bg-white p-2.5 pb-3 shadow-soft transition-[rotate,scale] duration-300 hover:scale-105 hover:rotate-0 sm:p-3 ${["-rotate-3", "rotate-2", "-rotate-1", "rotate-3", "-rotate-2", "rotate-1"][index]}`}
            >
              <span aria-hidden="true" className="absolute -top-3 left-1/2 h-6 w-20 -translate-x-1/2 -rotate-3 bg-lilac/80" />
              <div role="img" aria-label={photo.caption} className={`${photo.color} relative aspect-square overflow-hidden`}>
                {SCENES[photo.id]}
              </div>
              <figcaption className="mt-2 flex items-center justify-between gap-2 font-display font-bold sm:text-lg">
                {photo.caption}
                <Paw className="size-5 shrink-0 text-pink" />
              </figcaption>
            </figure>
          </li>
        ))}
      </ul>
    </section>
  );
}
