import { CatFace } from "@/components/art/Mascots";
import { FAQS } from "@/lib/content/home";
import SectionTitle from "./SectionTitle";

export default function Faq() {
  return (
    <section id="hoi-dap" className="mx-auto grid max-w-6xl gap-10 px-5 py-16 lg:grid-cols-[0.7fr_1.3fr]">
      <div>
        <SectionTitle title="Sen hỏi, PawMew trả lời" />
        <CatFace fur="#ffb7c5" className="bob reveal mt-8 hidden w-48 lg:block" />
      </div>
      <div className="space-y-3">
        {FAQS.map((item) => (
          <details key={item.q} name="faq" className="reveal group rounded-[24px] border-2 border-cocoa/15 bg-white open:border-cocoa">
            <summary className="flex cursor-pointer list-none items-center justify-between gap-4 px-5 py-4 text-lg font-extrabold [&::-webkit-details-marker]:hidden">
              {item.q}
              <span aria-hidden="true" className="grid size-8 shrink-0 place-items-center rounded-full bg-peach text-xl transition-transform group-open:rotate-45">
                +
              </span>
            </summary>
            <p className="px-5 pb-5 text-cocoa/80">{item.a}</p>
          </details>
        ))}
      </div>
    </section>
  );
}
