"use client";

import { useCallback, useState } from "react";
import Stars from "@/components/ui/Stars";
import { listAdminReviews } from "@/lib/api/booking";
import { formatDateTime } from "@/lib/booking";
import { useLoad } from "@/lib/useLoad";
import { useAdmin } from "../../../_components/adminContext";
import DataTable from "../../../_components/DataTable";
import { Card, Empty, Failed, Loading, matches, PageHeader, Person, SearchInput, Toolbar } from "../../../_components/ui";
import ReviewDialog from "./ReviewDialog";

const COLUMNS = [
  { key: "reviewer", header: "Khách", sort: (row) => row.reviewerName, cell: (row) => <Person name={row.reviewerName} sub={row.bookingCode} /> },
  { key: "sitter", header: "Người chăm", hide: "lg", sort: (row) => row.sitterName, cell: (row) => <span className="font-bold">{row.sitterName}</span> },
  { key: "rating", header: "Sao", sort: (row) => row.rating, cell: (row) => <span className="whitespace-nowrap"><Stars value={row.rating} /></span> },
  {
    key: "comment",
    header: "Nhận xét",
    hide: "sm",
    cell: (row) => <span className={`line-clamp-2 max-w-md break-words ${row.comment ? "" : "text-stone-400"}`}>{row.comment ?? "Chỉ chấm sao"}</span>,
  },
  { key: "created", header: "Ngày gửi", hide: "xl", sort: (row) => Date.parse(row.createdAt), cell: (row) => <span className="whitespace-nowrap">{formatDateTime(row.createdAt)}</span> },
];

export default function ReviewsAdminView() {
  const { token, notify } = useAdmin();
  const [tab, setTab] = useState("visible");
  const [query, setQuery] = useState("");
  const [openId, setOpenId] = useState(null);
  const load = useCallback(() => listAdminReviews(token, tab === "hidden"), [token, tab]);
  const { loading, data: items, error, reload } = useLoad(load);

  const shown = items?.filter((row) => matches(query, [row.bookingCode, row.reviewerName, row.sitterName, row.comment])) ?? [];
  const open = items?.find((row) => row.id === openId);

  let body;
  if (loading) body = <Loading />;
  else if (error) body = <Failed title="Chưa tải được đánh giá" error={error} onRetry={reload} />;
  else if (items.length === 0) body = <Empty title={tab === "hidden" ? "Chưa ẩn đánh giá nào" : "Chưa có đánh giá nào"} />;
  else if (shown.length === 0) body = <Empty title="Không tìm thấy đánh giá nào">Thử mã đơn, tên hoặc từ trong nhận xét.</Empty>;
  else body = <DataTable key={tab} rows={shown} columns={COLUMNS} rowKey={(row) => row.id} onRowClick={(row) => setOpenId(row.id)} />;

  return (
    <div className="space-y-4">
      <PageHeader title="Đánh giá" description="Bấm vào một đánh giá để đọc đầy đủ và ẩn nếu cần." onReload={reload} />
      <Card>
        <Toolbar
          value={tab}
          onChange={setTab}
          tabs={[
            { value: "visible", label: "Đang hiện" },
            { value: "hidden", label: "Đã ẩn" },
          ]}
        >
          <SearchInput value={query} onChange={setQuery} placeholder="Mã đơn, tên, nội dung" />
        </Toolbar>
        {body}
      </Card>

      {open && (
        <ReviewDialog
          review={open}
          token={token}
          onClose={() => setOpenId(null)}
          onDone={() => {
            notify(open.hidden ? "Đã hiện lại đánh giá." : "Đã ẩn đánh giá.");
            setOpenId(null);
            reload();
          }}
        />
      )}
    </div>
  );
}
