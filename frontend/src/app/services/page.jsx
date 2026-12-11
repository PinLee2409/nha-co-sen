import Link from "next/link";
import ServiceArt from "@/components/art/ServiceArt";
import SiteFooter from "@/components/layout/SiteFooter";
import SiteHeader from "@/components/layout/SiteHeader";
import { button } from "@/components/ui/button";
import Icon from "@/components/ui/Icon";
import { SERVICES } from "@/lib/sitter";

export const metadata = { title: "Dịch vụ | PawMew" };

export default function ServicesPage() {
  return (
    <>
      <SiteHeader />
      <main className="mx-auto w-full max-w-5xl px-5 py-12">
        <h1 className="text-4xl font-extrabold sm:text-5xl">Dịch vụ chăm bé</h1>
        <p className="mt-3 max-w-xl text-lg text-cocoa/75">Mỗi người chăm tự chọn việc họ nhận làm và đặt giá riêng.</p>

        <div className="mt-10 space-y-6">
          {Object.entries(SERVICES).map(([id, service], index) => (
            <section key={id} id={id} className={`${service.color} flex scroll-mt-28 flex-col items-center gap-6 rounded-[28px] p-6 sm:p-8 ${index % 2 ? "sm:flex-row-reverse" : "sm:flex-row"}`}>
              <ServiceArt kind={service.art} className="w-44 shrink-0" />
              <div className="flex-1">
                <h2 className="text-3xl font-extrabold">{service.label}</h2>
                <p className="mt-1 text-lg">{service.summary}</p>
                <ul className="mt-4 space-y-2">
                  {service.details.map((detail) => (
                    <li key={detail} className="flex gap-2">
                      <Icon name="check" className="mt-0.5 size-5 shrink-0" />
                      {detail}
                    </li>
                  ))}
                </ul>
                <p className="mt-4 inline-block rounded-full border-2 border-cocoa bg-white px-3 py-0.5 text-sm font-extrabold">Tính theo {service.unit}</p>
              </div>
            </section>
          ))}
        </div>

        <div className="mt-10 text-center">
          <Link href="/pricing" className={button("pink", "lg")}>
            Xem bảng giá
          </Link>
        </div>
      </main>
      <SiteFooter />
    </>
  );
}
