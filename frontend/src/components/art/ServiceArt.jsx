// Hình minh họa riêng cho từng dịch vụ
import { CatHead, DogHead } from "./Mascots";

const INK = "#49362f";
const s = { stroke: INK, strokeWidth: 3, strokeLinejoin: "round", strokeLinecap: "round" };

const ART = {
  hotel: (
    <>
      <path d="M18 52L60 16l42 36z" fill="#ffb7c5" {...s} />
      <rect x="28" y="52" width="64" height="40" rx="4" fill="#fff" {...s} />
      <path d="M46 92V76a14 14 0 0128 0v16z" fill="#ffd3b6" {...s} />
      <g transform="translate(47 70) scale(.13)"><CatHead fur="#dcd0ff" /></g>
    </>
  ),
  bath: (
    <>
      <g transform="translate(34 6) scale(.27)"><DogHead /></g>
      <path d="M16 52h88c0 22-14 34-30 34H46c-16 0-30-12-30-34z" fill="#fff" {...s} />
      <path d="M34 86l-6 8M86 86l6 8" {...s} />
      {[[30, 48, 9], [45, 52, 7], [82, 50, 10], [94, 34, 5], [22, 30, 4]].map(([x, y, r]) => (
        <circle key={x} cx={x} cy={y} r={r} fill="#dff3ff" {...s} strokeWidth="2" />
      ))}
    </>
  ),
  walk: (
    <>
      <path d="M10 90h100" fill="none" {...s} />
      <g transform="translate(46 20) scale(.27)"><DogHead /></g>
      <path d="M64 76C44 92 22 80 22 58V34" fill="none" {...s} stroke="#ff8fa6" strokeWidth="5" />
      <circle cx="22" cy="24" r="10" fill="none" {...s} stroke="#ff8fa6" strokeWidth="5" />
      <path d="M96 22l3 7 7 3-7 3-3 7-3-7-7-3 7-3z" fill="#ffd966" {...s} strokeWidth="2" />
    </>
  ),
  visit: (
    <>
      <path d="M30 92V44a30 30 0 0160 0v48z" fill="#fff" {...s} />
      <g transform="translate(37 38) scale(.23)"><CatHead fur="#dcd0ff" /></g>
      <path d="M16 92h88" fill="none" {...s} />
      <path d="M100 38S88 31 88 23a6 6 0 0112-3 6 6 0 0112 3c0 8-12 15-12 15z" fill="#ffb7c5" {...s} strokeWidth="2" />
    </>
  ),
};

export default function ServiceArt({ kind, className }) {
  return (
    <svg viewBox="0 0 120 100" aria-hidden="true" className={className}>
      {ART[kind]}
    </svg>
  );
}
