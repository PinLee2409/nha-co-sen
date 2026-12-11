import { Paw } from "@/components/art/Doodles";

export default function SectionTitle({ title, children, center = false }) {
  return (
    <div className={`reveal max-w-2xl ${center ? "mx-auto text-center" : ""}`}>
      <h2 className="text-4xl leading-tight font-extrabold text-balance sm:text-5xl">
        {title} <Paw className="inline size-7 rotate-12 text-pink" />
      </h2>
      {children && <p className="mt-3 text-lg text-cocoa/75">{children}</p>}
    </div>
  );
}
