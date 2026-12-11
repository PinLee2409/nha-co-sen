import Link from "next/link";
import { Paw } from "@/components/art/Doodles";

export default function Logo() {
  return (
    <Link href="/" className="inline-flex items-center gap-2" aria-label="PawMew, về trang chủ">
      <span className="grid size-11 -rotate-6 place-items-center rounded-[40%_45%_40%_50%] border-2 border-cocoa bg-pink">
        <Paw className="size-7" />
      </span>
      <span className="font-display text-3xl font-extrabold">PawMew</span>
    </Link>
  );
}
