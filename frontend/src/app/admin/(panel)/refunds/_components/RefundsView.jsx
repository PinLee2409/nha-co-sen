"use client";

import { useCallback, useState } from "react";
import { completeRefund, listRefunds } from "@/lib/api/payment";
import { formatDateTime } from "@/lib/booking";
import { formatMoney } from "@/lib/sitter";
import { useLoad } from "@/lib/useLoad";
import { useAdmin } from "../../../_components/adminContext";
import DataTable from "../../../_components/DataTable";
import TransferDialog from "../../../_components/TransferDialog";
import { adminButton, Badge, Card, CopyButton, Empty, Failed, Loading, matches, PageHeader, SearchInput, Toolbar } from "../../../_components/ui";

const REASON = { CANCELLATION: "Huỷ đơn", DUPLICATE: "Thanh toán trùng", ORPHANED: "Đơn đã đóng" };

const columnsFor = (onRecord) => [
  { key: "code", header: "Đơn", sort: (row) => row.bookingCode, cell: (row) => <span className="font-extrabold whitespace-nowrap">{row.bookingCode}</span> },
  { key: "reason", header: "Lý do", hide: "md", cell: (row) => <Badge>{REASON[row.reason]}</Badge> },
  { key: "amount", header: "Số tiền", right: true, sort: (row) => row.amount, cell: (row) => <span className="font-bold whitespace-nowrap tabular-nums">{formatMoney(row.amount)}</span> },
  {
    key: "bank",
    header: "Tài khoản nhận",
    cell: (row) =>
      row.refundBankInfo ? (
        <span className="flex items-center gap-1">
          <span className="min-w-0 break-words">{row.refundBankInfo}</span>
          <CopyButton text={row.refundBankInfo} label="Chép tài khoản nhận" />
        </span>
      ) : (
        <Badge tone="amber">Khách chưa nhập</Badge>
      ),
  },
  { key: "requested", header: "Yêu cầu lúc", hide: "lg", sort: (row) => Date.parse(row.requestedAt), cell: (row) => <span className="whitespace-nowrap">{formatDateTime(row.requestedAt)}</span> },
  {
    key: "done",
    header: "Xử lý",
    right: true,
    cell: (row) =>
      row.status === "COMPLETED" ? (
        <>
          <span className="block whitespace-nowrap">{formatDateTime(row.completedAt)}</span>
          <span className="block text-xs text-stone-500">Mã {row.transferRef}</span>
        </>
      ) : (
        <button type="button" onClick={() => onRecord(row)} disabled={!row.refundBankInfo} className={adminButton("primary")}>
          Ghi nhận
        </button>
      ),
  },
];

export default function RefundsView() {
  const { token, money, refresh, notify } = useAdmin();
  const [tab, setTab] = useState("PENDING");
  const [query, setQuery] = useState("");
  const [paying, setPaying] = useState(null);
  const load = useCallback(() => listRefunds(token, tab), [token, tab]);
  const { loading, data: items, error, reload } = useLoad(load);

  const reloadAll = () => {
    reload();
    refresh();
  };
  const shown = items?.filter((row) => matches(query, [row.bookingCode, row.refundBankInfo, row.transferRef])) ?? [];

  let body;
  if (loading) body = <Loading />;
  else if (error) body = <Failed title="Chưa tải được khoản hoàn" error={error} onRetry={reload} />;
  else if (items.length === 0) body = <Empty title={tab === "PENDING" ? "Không còn khoản nào chờ hoàn" : "Chưa hoàn khoản nào"} />;
  else if (shown.length === 0) body = <Empty title="Không tìm thấy khoản nào">Thử mã đơn hoặc số tài khoản khác.</Empty>;
  else body = <DataTable key={tab} rows={shown} columns={columnsFor(setPaying)} rowKey={(row) => row.id} />;

  return (
    <div className="space-y-4">
      <PageHeader title="Hoàn tiền" description="Tiền trả lại cho khách, bạn chuyển khoản thủ công rồi ghi nhận." onReload={reloadAll} />
      <Card>
        <Toolbar
          value={tab}
          onChange={setTab}
          tabs={[
            { value: "PENDING", label: "Chờ hoàn", count: money.data?.refunds.count },
            { value: "COMPLETED", label: "Đã hoàn" },
          ]}
        >
          <SearchInput value={query} onChange={setQuery} placeholder="Mã đơn, số tài khoản" />
        </Toolbar>
        {body}
      </Card>
      {paying && (
        <TransferDialog
          title="Ghi nhận hoàn tiền"
          who={{ label: "Đơn", value: `${paying.bookingCode} · ${REASON[paying.reason]}` }}
          amount={paying.amount}
          bankInfo={paying.refundBankInfo}
          onClose={() => setPaying(null)}
          onSubmit={async (reference) => {
            await completeRefund(token, paying.id, reference);
            notify(`Đã ghi nhận hoàn ${formatMoney(paying.amount)}.`);
            setPaying(null);
            reloadAll();
          }}
        />
      )}
    </div>
  );
}
