// Lớp CSS cho nút dạng viên thuốc; dùng được cho cả <button> và <Link>
const BASE =
  "boing inline-flex cursor-pointer items-center justify-center gap-2 rounded-full border-2 border-cocoa font-extrabold shadow-pop disabled:cursor-wait disabled:opacity-60";

const TONES = {
  pink: "bg-pink",
  peach: "bg-peach",
  white: "bg-white",
  mint: "bg-mint",
};

const SIZES = {
  sm: "h-10 px-4 text-sm",
  md: "h-12 px-6",
  lg: "h-14 px-8 text-lg",
};

export const button = (tone = "pink", size = "md") => `${BASE} ${TONES[tone]} ${SIZES[size]}`;
