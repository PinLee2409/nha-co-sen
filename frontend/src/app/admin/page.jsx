import AdminShell from "./_components/AdminShell";
import AdminView from "./_components/AdminView";

export const metadata = { title: "Quản trị | PawMew", robots: { index: false } };

export default function AdminPage() {
  return (
    <AdminShell>
      <AdminView />
    </AdminShell>
  );
}
