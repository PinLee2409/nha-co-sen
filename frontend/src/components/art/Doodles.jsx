// Hình trang trí nhỏ: dấu chân, xương, trái tim, mây, đường lượn sóng
export function Paw({ className = "size-6" }) {
  return (
    <svg viewBox="0 0 48 48" aria-hidden="true" className={className} fill="currentColor">
      <ellipse cx="10" cy="21" rx="5" ry="6.5" />
      <ellipse cx="19" cy="11" rx="5" ry="7" />
      <ellipse cx="31" cy="11" rx="5" ry="7" />
      <ellipse cx="40" cy="21" rx="5" ry="6.5" />
      <path d="M25 22c8 0 14 9 14 15 0 5-4 7-8 6-2-.5-4-1.5-6-1.5s-4 1-6 1.500c-4 1-8-1-8-6 0-6 6-15 14-15z" />
    </svg>
  );
}

export function Bone({ className = "w-12" }) {
  return (
    <svg viewBox="0 0 64 32" aria-hidden="true" className={className}>
      <path d="M16 11h32a8 8 0 1110 5 8 8 0 11-10 5H16A8 8 0 116 16a8 8 0 1110-5z" fill="#fff" stroke="#49362f" strokeWidth="3" strokeLinejoin="round" />
    </svg>
  );
}

export function Heart({ className = "size-8", color = "#ffb7c5" }) {
  return (
    <svg viewBox="0 0 32 32" aria-hidden="true" className={className}>
      <path d="M16 28S3 20 3 11a7 7 0 0113-3.500A7 7 0 0129 11c0 9-13 17-13 17z" fill={color} stroke="#49362f" strokeWidth="2.5" strokeLinejoin="round" />
    </svg>
  );
}

export function Cloud({ className = "w-24" }) {
  return (
    <svg viewBox="0 0 120 60" aria-hidden="true" className={className} fill="#fff">
      <path d="M26 56a22 22 0 010-44 26 26 0 0146-4 20 20 0 0128 18 16 16 0 01-4 30z" />
    </svg>
  );
}

// Đường cong ngăn giữa hai khối; color là màu của khối nằm dưới
export function Wave({ color = "#fff", flip = false }) {
  return (
    <svg viewBox="0 0 1440 80" preserveAspectRatio="none" aria-hidden="true" className={`block h-10 w-full sm:h-20 ${flip ? "rotate-180" : ""}`}>
      <path d="M0 48C180 0 360 0 560 36s380 48 560 20 240-40 320-20v44H0z" fill={color} />
    </svg>
  );
}

// Vệt dấu chân đi chéo, hiện dần khi cuộn tới
export function PawTrail({ className = "" }) {
  return (
    <div aria-hidden="true" className={`pointer-events-none flex justify-center gap-6 text-cocoa/15 ${className}`}>
      {[-20, 16, -14, 22, -18].map((angle, index) => (
        <span key={index} className="reveal" style={{ marginTop: index % 2 ? 18 : 0 }}>
          <span className="block" style={{ rotate: `${90 + angle}deg` }}>
            <Paw className="size-7" />
          </span>
        </span>
      ))}
    </div>
  );
}
