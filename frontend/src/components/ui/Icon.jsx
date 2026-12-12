// Bộ icon nét tròn, dùng chung toàn site
const PATHS = {
  bell: "M18 8a6 6 0 10-12 0c0 7-3 9-3 9h18s-3-2-3-9M13.700 21a2 2 0 01-3.400 0",
  calendar: "M5 6h14a2 2 0 012 2v10a2 2 0 01-2 2H5a2 2 0 01-2-2V8a2 2 0 012-2zM3 11h18M8 3v5M16 3v5",
  camera: "M4 8h3l2-3h6l2 3h3a1 1 0 011 1v9a1 1 0 01-1 1H4a1 1 0 01-1-1V9a1 1 0 011-1zM12 17a4 4 0 100-8 4 4 0 000 8z",
  shield: "M12 3l8 3v6c0 5-3.500 8-8 9-4.500-1-8-4-8-9V6zM8.500 12l2.500 2.500 4.500-5",
  bowl: "M3 11h18c0 5-4 9-9 9s-9-4-9-9zM8 7c0-2 2-2 2-4M14 7c0-2 2-2 2-4",
  heart: "M12 20S3 14.500 3 8.500A4.500 4.500 0 0112 6a4.500 4.500 0 019 2.500C21 14.500 12 20 12 20z",
  phone: "M5 4h4l2 5-2.500 1.500a11 11 0 005 5L15 13l5 2v4a2 2 0 01-2 2A16 16 0 013 6a2 2 0 012-2z",
  mail: "M4 5h16a1 1 0 011 1v12a1 1 0 01-1 1H4a1 1 0 01-1-1V6a1 1 0 011-1zM3 7l9 7 9-7",
  pin: "M12 21s7-6 7-12a7 7 0 10-14 0c0 6 7 12 7 12zM12 11.500a2.500 2.500 0 100-5 2.500 2.500 0 000 5z",
  clock: "M12 21a9 9 0 100-18 9 9 0 000 18zM12 7v5l3 2",
  menu: "M4 7h16M4 12h16M4 17h16",
  close: "M6 6l12 12M18 6L6 18",
  check: "M4 12.500l5 5L20 7",
  user: "M12 12a4.500 4.500 0 100-9 4.500 4.500 0 000 9zM4 21c0-4.500 3.500-7 8-7s8 2.500 8 7",
  arrow: "M4 12h15M13 6l6 6-6 6",
  grid: "M4 4h7v7H4zM13 4h7v4h-7zM13 11h7v9h-7zM4 14h7v6H4z",
  wallet: "M3 7a2 2 0 012-2h13v4M3 7v11a2 2 0 002 2h15a1 1 0 001-1V10a1 1 0 00-1-1H5a2 2 0 01-2-2zM16 14.500h2",
  refund: "M9 14l-5-5 5-5M4 9h10a6 6 0 010 12h-3",
  logout: "M9 4H5a1 1 0 00-1 1v14a1 1 0 001 1h4M15 8l4 4-4 4M19 12H9",
  home: "M4 11l8-7 8 7M6 10v10h12V10",
  copy: "M9 9h10a1 1 0 011 1v10a1 1 0 01-1 1H9a1 1 0 01-1-1V10a1 1 0 011-1zM4 15V4a1 1 0 011-1h11",
  search: "M11 18a7 7 0 100-14 7 7 0 000 14zM20 20l-4-4",
  refresh: "M20 11a8 8 0 10-2.300 6.300M20 5v6h-6",
  chevron: "M6 9l6 6 6-6",
  star: "M12 3l2.700 5.600 6.100.800-4.500 4.300 1.100 6.100L12 17l-5.400 2.800 1.100-6.100-4.500-4.300 6.100-.800z",
};

export default function Icon({ name, className = "size-5", filled = false }) {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true" className={className} fill={filled ? "currentColor" : "none"} stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d={PATHS[name]} />
    </svg>
  );
}
