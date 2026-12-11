import { CatFace, DogFace } from "@/components/art/Mascots";
import Icon from "@/components/ui/Icon";
import { REVIEWS } from "@/lib/mock/home";
import SectionTitle from "./SectionTitle";

export default function Reviews() {
  return (
    <section className="mx-auto max-w-6xl px-5 py-16">
      <SectionTitle title="Các sen kể lại" center />
      <ul className="mt-10 grid gap-8 lg:grid-cols-3">
        {REVIEWS.map((review, index) => {
          const Face = review.pet === "cat" ? CatFace : DogFace;
          return (
            <li key={review.owner} className={`reveal flex flex-col ${index === 1 ? "lg:mt-10" : ""}`}>
              <blockquote className={`${review.color} relative flex-1 rounded-[28px] p-6 text-lg`}>
                <p aria-label={`${review.stars} trên 5 sao`} className="mb-3 flex gap-1">
                  {[1, 2, 3, 4, 5].map((star) => (
                    <Icon key={star} name="star" filled={star <= review.stars} className="size-5" />
                  ))}
                </p>
                {review.text}
                <span aria-hidden="true" className={`${review.color} absolute -bottom-3 left-10 size-7 rotate-45 rounded-[4px]`} />
              </blockquote>
              <div className="mt-6 flex items-center gap-3 pl-3">
                <span className="grid size-14 place-items-center rounded-full border-2 border-cocoa bg-white pr-3 font-display text-xl font-extrabold">
                  {review.owner.split(" ").at(-1)[0]}
                </span>
                <span className="-ml-6 grid size-11 place-items-center self-end rounded-full border-2 border-cocoa bg-cream">
                  <Face className="w-8" />
                </span>
                <p>
                  <span className="block font-extrabold">{review.owner}</span>
                  <span className="text-sm">sen của {review.petName}</span>
                </p>
              </div>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
