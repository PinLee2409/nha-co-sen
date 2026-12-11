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
  day: (
    <>
      <path d="M60 8v10M60 82v10M18 50h10M92 50h10M30 20l7 7M83 73l7 7M30 80l7-7M83 27l7-7" fill="none" {...s} />
      <circle cx="60" cy="50" r="25" fill="#ffd966" {...s} />
      <path d="M49 47q4-5 8 0M63 47q4-5 8 0M51 58q9 9 18 0" fill="none" {...s} />
    </>
  ),
  night: (
    <>
      <path d="M72 14a38 38 0 1024 56 32 32 0 01-24-56z" fill="#fff3b0" {...s} />
      <path d="M44 52q5 5 10 0M54 68q6 4 11-2" fill="none" {...s} />
      <path d="M96 22l3 7 7 3-7 3-3 7-3-7-7-3 7-3zM22 20l2 5 5 2-5 2-2 5-2-5-5-2 5-2z" fill="#fff" {...s} strokeWidth="2" />
    </>
  ),
  long: (
    <>
      <rect x="24" y="20" width="72" height="68" rx="10" fill="#fff" {...s} />
      <path d="M24 38h72" {...s} />
      <path d="M42 12v16M78 12v16" fill="none" {...s} strokeWidth="5" />
      <path d="M60 78S40 66 40 54a10 10 0 0120-4 10 10 0 0120 4c0 12-20 24-20 24z" fill="#ffb7c5" {...s} />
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
  ride: (
    <>
      <path d="M14 72V52c0-4 3-6 7-7l12-3 12-18c2-3 5-4 8-4h26c4 0 7 2 9 5l10 19c5 2 8 5 8 10v18z" fill="#ffb7c5" {...s} />
      <path d="M48 44l8-14h22l8 14z" fill="#dff3ff" {...s} />
      <g transform="translate(55 28) scale(.13)"><CatHead fur="#ffd3b6" /></g>
      <circle cx="36" cy="74" r="11" fill="#fff" {...s} />
      <circle cx="86" cy="74" r="11" fill="#fff" {...s} />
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
