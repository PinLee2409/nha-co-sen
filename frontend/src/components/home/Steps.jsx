import { Paw } from "@/components/art/Doodles";
import { STEPS } from "@/lib/content/home";
import SectionTitle from "./SectionTitle";

export default function Steps() {
  return (
    <section className="mx-auto max-w-6xl px-5 py-16">
      <SectionTitle title="Chuẩn bị gửi bé" center />
      <ol className="mt-12 grid gap-4 lg:grid-cols-4 lg:gap-0">
        {STEPS.map((step, index) => (
          <li key={step.title} className="reveal relative flex flex-col items-center px-4 text-center">
            {/* Đường nét đứt có dấu chân nối sang bước kế tiếp */}
            {index < STEPS.length - 1 && (
              <span aria-hidden="true" className="absolute top-11 left-[calc(50%+3.5rem)] hidden w-[calc(100%-7rem)] border-t-4 border-dashed border-cocoa/25 lg:block">
                <Paw className="absolute -top-4 left-1/2 size-7 -translate-x-1/2 rotate-90 text-cocoa/60" />
              </span>
            )}
            <span className={`${step.color} grid size-24 place-items-center rounded-full border-2 border-cocoa font-display text-4xl font-extrabold shadow-pop`}>
              {index + 1}
            </span>
            <h3 className="mt-4 text-2xl font-bold">{step.title}</h3>
            <p className="mt-1 max-w-56 text-cocoa/75">{step.text}</p>
            {index < STEPS.length - 1 && (
              <span aria-hidden="true" className="mt-3 h-10 border-l-4 border-dashed border-cocoa/25 lg:hidden" />
            )}
          </li>
        ))}
      </ol>
    </section>
  );
}
