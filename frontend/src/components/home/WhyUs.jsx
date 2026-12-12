import { Heart, Paw } from "@/components/art/Doodles";
import { Cat, Dog } from "@/components/art/Mascots";
import Icon from "@/components/ui/Icon";
import { REASONS } from "@/lib/content/home";
import SectionTitle from "./SectionTitle";

const COLORS = ["bg-pink", "bg-mint", "bg-lilac", "bg-peach"];

export default function WhyUs() {
  return (
    <section id="ve-chung-toi" className="mx-auto grid max-w-6xl items-center gap-12 px-5 py-20 lg:grid-cols-[0.85fr_1.15fr]">
      <div aria-hidden="true" className="reveal relative mx-auto aspect-square w-full max-w-sm rounded-[58%_42%_52%_48%/48%_55%_45%_52%] border-2 border-cocoa bg-mint">
        <Dog className="absolute bottom-[12%] left-[12%] w-[46%]" fur="#ffd3b6" ear="#a8735a" />
        <Cat sleepy className="absolute right-[12%] bottom-[12%] w-[38%]" fur="#fff" />
        <Heart className="bob absolute top-[14%] left-[46%] w-14" />
        <Paw className="bob-slow absolute top-[26%] right-[16%] size-10 rotate-12" />
      </div>
      <div>
        <SectionTitle title="Sao sen yên tâm giao bé cho PawMew?" />
        <ul className="mt-8 grid gap-x-8 gap-y-7 sm:grid-cols-2">
          {REASONS.map((reason, index) => (
            <li key={reason.title} className="reveal flex gap-4">
              <span className={`${COLORS[index % COLORS.length]} grid size-14 shrink-0 place-items-center rounded-[45%_55%_50%_50%] border-2 border-cocoa`}>
                <Icon name={reason.icon} className="size-7" />
              </span>
              <div>
                <h3 className="text-xl font-bold">{reason.title}</h3>
                <p className="text-cocoa/75">{reason.text}</p>
              </div>
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}
