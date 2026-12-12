import AdminShell from "../_components/AdminShell";
import PayoutsView from "./_components/PayoutsView";

export const metadata = { title: "Tiền công | Quản trị PawMew", robots: { index: false } };

export default function AdminPayoutsPage() {
  return (
    <AdminShell>
      <PayoutsView />
    </AdminShell>
  );
}
