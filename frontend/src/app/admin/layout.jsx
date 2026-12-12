import AdminScale from "./_components/AdminScale";
import "./admin.css";

export default function AdminRootLayout({ children }) {
  return (
    <>
      <AdminScale />
      {children}
    </>
  );
}
