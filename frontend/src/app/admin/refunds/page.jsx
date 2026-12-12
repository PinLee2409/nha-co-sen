import AdminShell from "../_components/AdminShell";
import RefundsView from "./_components/RefundsView";

export const metadata = { title: "Hoàn tiền | Quản trị PawMew", robots: { index: false } };

export default function AdminRefundsPage() {
  return (
    <AdminShell>
      <RefundsView />
    </AdminShell>
  );
}
