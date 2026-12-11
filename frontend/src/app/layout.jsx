import { Baloo_2, Nunito } from "next/font/google";
import "./globals.css";

const heading = Baloo_2({
  variable: "--font-heading",
  subsets: ["latin", "vietnamese"],
});

const body = Nunito({
  variable: "--font-body",
  subsets: ["latin", "vietnamese"],
});

export const metadata = {
  title: "PawMew – Ngôi nhà thứ hai của bé",
  description: "PawMew trông giữ và chăm sóc chó mèo khi bạn về quê, du lịch, công tác hay bận việc.",
};

export default function RootLayout({ children }) {
  return (
    <html lang="vi" data-scroll-behavior="smooth" className={`${heading.variable} ${body.variable} h-full antialiased`}>
      <body className="flex min-h-full flex-col">{children}</body>
    </html>
  );
}
