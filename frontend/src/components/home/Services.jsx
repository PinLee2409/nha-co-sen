import Link from "next/link";
import ServiceArt from "@/components/art/ServiceArt";
import { button } from "@/components/ui/button";
import { SERVICES } from "@/lib/sitter";
import SectionTitle from "./SectionTitle";

// Bản tóm tắt trên trang chủ; chi tiết ở /services
export default function Services() {
  return (
    <section id="dich-vu" className="mx-auto max-w-6xl px-5 py-20">
      <SectionTitle title="Bé cần gì, PawMew lo nấy">Từ vài tiếng bận việc tới cả tuần về quê.</SectionTitle>
      <ul className="mt-10 grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
        {Object.entries(SERVICES).map(([id, service]) => (
          <li key={id} className="reveal">
            <Link href={`/services#${id}`} className={`${service.color} flex h-full flex-col rounded-[28px] p-6 transition-[translate,box-shadow] duration-300 hover:-translate-y-2 hover:shadow-soft`}>
              <ServiceArt kind={service.art} className="h-28 self-start" />
              <h3 className="mt-3 text-2xl font-extrabold">{service.label}</h3>
              <p className="mt-1">{service.summary}</p>
            </Link>
          </li>
        ))}
      </ul>
      <div className="mt-8 flex flex-wrap justify-center gap-3">
        <Link href="/services" className={button("white")}>
          Xem tất cả dịch vụ
        </Link>
        <Link href="/pricing" className={button("pink")}>
          Xem bảng giá
        </Link>
      </div>
    </section>
  );
}
