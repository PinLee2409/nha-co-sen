import Link from "next/link";
import { Wave } from "@/components/art/Doodles";
import { Cat, Dog } from "@/components/art/Mascots";
import Icon from "@/components/ui/Icon";
import { CONTACT, NAV } from "@/lib/mock/home";
import Logo from "./Logo";

export default function SiteFooter() {
  return (
    <footer id="lien-he" className="mt-auto">
      <div className="relative">
        <div className="pointer-events-none absolute right-6 bottom-1 flex items-end sm:right-24">
          <Cat className="w-20 sm:w-28" fur="#dcd0ff" />
          <Dog className="-ml-3 w-24 sm:w-32" />
        </div>
        <Wave color="#ffd3b6" />
      </div>
      <div className="bg-peach">
        <div className="mx-auto grid max-w-6xl gap-10 px-5 py-12 md:grid-cols-[1.3fr_1fr_1fr]">
          <div>
            <Logo />
            <p className="mt-3 max-w-xs">Ngôi nhà thứ hai của bé, mỗi khi bạn phải đi xa.</p>
            <ul className="mt-5 flex gap-2 text-sm font-extrabold">
              {["Facebook", "Instagram", "Zalo"].map((name) => (
                <li key={name} className="rounded-full border-2 border-cocoa bg-white px-3 py-1">
                  {name}
                </li>
              ))}
            </ul>
          </div>
          <div>
            <h2 className="text-xl font-bold">Ghé PawMew</h2>
            <ul className="mt-3 space-y-2.5">
              {[
                ["pin", CONTACT.address],
                ["phone", CONTACT.phone],
                ["mail", CONTACT.email],
                ["clock", CONTACT.hours],
              ].map(([icon, text]) => (
                <li key={icon} className="flex gap-2.5">
                  <Icon name={icon} className="mt-0.5 size-5 shrink-0" />
                  {text}
                </li>
              ))}
            </ul>
          </div>
          <div>
            <h2 className="text-xl font-bold">Xem thêm</h2>
            <ul className="mt-3 space-y-2">
              {[...NAV.slice(1, 4), { href: "/#hoi-dap", label: "Chính sách gửi và hủy lịch" }].map((item) => (
                <li key={item.href}>
                  <Link href={item.href} className="underline-offset-4 hover:underline">
                    {item.label}
                  </Link>
                </li>
              ))}
            </ul>
          </div>
        </div>
        <p className="border-t-2 border-cocoa/10 py-4 text-center text-sm">© 2026 PawMew</p>
      </div>
    </footer>
  );
}
