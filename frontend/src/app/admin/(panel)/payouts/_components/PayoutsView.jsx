"use client";

import { useCallback, useState } from "react";
import { listPayouts, payPayout } from "@/lib/api/payment";
import { EARNING_REASON, formatDateTime } from "@/lib/booking";
import { formatMoney } from "@/lib/sitter";
import { useLoad } from "@/lib/useLoad";
import { useAdmin } from "../../../_components/adminContext";
import DataTable from "../../../_components/DataTable";
import Dialog from "../../../_components/Dialog";
import TransferDialog from "../../../_components/TransferDialog";
import { adminButton, Badge, Card, CopyButton, Empty, Failed, Loading, matches, PageHeader, Person, SearchInput, Toolbar } from "../../../_components/ui";

const keyOf = (payout) => `${payout.sitterId}:${payout.paidAt ?? ""}:${payout.transferRef ?? ""}`;

const columnsFor = (onRecord) => [
  { key: "sitter", header: "Người chăm", sort: (row) => row.name, cell: (row) => <Person name={row.name} sub={row.phone} /> },
  { key: "count", header: "Số đơn", hide: "sm", right: true, sort: (row) => row.items.length, cell: (row) => row.items.length },
  { key: "total", header: "Số tiền", right: true, sort: (row) => row.total, cell: (row) => <span className="font-bold whitespace-nowrap tabular-nums">{formatMoney(row.total)}</span> },
  {
    key: "bank",
    header: "Tài khoản nhận",
    hide: "md",
    cell: (row) =>
      row.bankInfo ? (
        <span className="flex items-center gap-1">
          <span className="min-w-0 break-words">{row.bankInfo}</span>
          <CopyButton text={row.bankInfo} label="Chép tài khoản nhận" />
        </span>
      ) : (
        <Badge tone="amber">Chưa nhập</Badge>
      ),
  },
  {
    key: "done",
    header: "Xử lý",
    right: true,
    cell: (row) =>
      row.paidAt ? (
        <>
          <span className="block whitespace-nowrap">{formatDateTime(row.paidAt)}</span>
          <span className="block text-xs text-stone-500">Mã {row.transferRef}</span>
        </>
      ) : (
        <button type="button" onClick={() => onRecord(row)} disabled={!row.bankInfo} className={adminButton("primary")}>
          Ghi nhận
        </button>
      ),
  },
];

// Các đơn làm nên một khoản tiền công
function ItemsDrawer({ payout, onClose }) {
  return (
    <Dialog drawer title={`Tiền công của ${payout.name}`} onClose={onClose}>
      <p className="text-2xl font-extrabold tabular-nums">{formatMoney(payout.total)}</p>
      <p className="text-stone-500">{payout.bankInfo ?? "Chưa nhập tài khoản nhận"}</p>
      <ul className="mt-4 divide-y divide-stone-100 border-y border-stone-200">
        {payout.items.map((item) => (
          <li key={item.id} className="flex justify-between gap-3 py-2.5">
            <span>
              <span className="block font-bold">{item.bookingCode}</span>
              <span className="block text-xs text-stone-500">{EARNING_REASON[item.type]}</span>
            </span>
            <span className="font-bold whitespace-nowrap tabular-nums">{formatMoney(item.amount)}</span>
          </li>
        ))}
      </ul>
    </Dialog>
  );
}

export default function PayoutsView() {
  const { token, sitters, money, refresh, notify } = useAdmin();
  const [tab, setTab] = useState("UNPAID");
  const [query, setQuery] = useState("");
  const [openKey, setOpenKey] = useState(null);
  const [paying, setPaying] = useState(null);
  const load = useCallback(() => listPayouts(token, tab), [token, tab]);
  const { loading, data: items, error, reload } = useLoad(load);

  // Payment chỉ biết id người chăm; tên và số điện thoại lấy từ identity. Lấy không được thì vẫn trả tiền được.
  const rows = items?.map((payout) => {
    const sitter = sitters.data?.find((item) => item.userId === payout.sitterId);
    return { ...payout, name: sitter?.fullName ?? "Người chăm", phone: sitter?.phone };
  });
  const shown = rows?.filter((row) => matches(query, [row.name, row.phone, row.bankInfo, row.transferRef])) ?? [];
  const open = rows?.find((row) => keyOf(row) === openKey);
  const reloadAll = () => {
    reload();
    refresh();
  };

  let body;
  if (loading) body = <Loading />;
  else if (error) body = <Failed title="Chưa tải được tiền công" error={error} onRetry={reload} />;
  else if (rows.length === 0) body = <Empty title={tab === "UNPAID" ? "Không còn khoản nào chờ trả" : "Chưa trả khoản nào"} />;
  else if (shown.length === 0) body = <Empty title="Không tìm thấy khoản nào">Thử tên hoặc số tài khoản khác.</Empty>;
  else body = <DataTable key={tab} rows={shown} columns={columnsFor(setPaying)} rowKey={keyOf} onRowClick={(row) => setOpenKey(keyOf(row))} />;

  return (
    <div className="space-y-4">
      <PageHeader title="Tiền công" description="Tiền trả cho người chăm. Bấm vào một dòng để xem gồm những đơn nào." onReload={reloadAll} />
      <Card>
        <Toolbar
          value={tab}
          onChange={setTab}
          tabs={[
            { value: "UNPAID", label: "Chờ trả", count: money.data?.payouts.count },
            { value: "PAID", label: "Đã trả" },
          ]}
        >
          <SearchInput value={query} onChange={setQuery} placeholder="Tên, số tài khoản" />
        </Toolbar>
        {body}
      </Card>
      {open && <ItemsDrawer payout={open} onClose={() => setOpenKey(null)} />}
      {paying && (
        <TransferDialog
          title="Ghi nhận trả công"
          who={{ label: "Người chăm", value: paying.name }}
          amount={paying.total}
          bankInfo={paying.bankInfo}
          onClose={() => setPaying(null)}
          onSubmit={async (reference) => {
            // Chỉ trả đúng những đơn đang hiện trên dòng: đơn mới phát sinh sẽ nằm ở lần tải sau
            await payPayout(token, paying.sitterId, paying.items.map((item) => item.id), reference);
            notify(`Đã ghi nhận trả ${formatMoney(paying.total)}.`);
            setPaying(null);
            reloadAll();
          }}
        />
      )}
    </div>
  );
}
