"use client";

import { useState } from "react";
import { KYC } from "@/lib/sitter";
import { useAdmin } from "../../../_components/adminContext";
import DataTable from "../../../_components/DataTable";
import { Badge, Card, Empty, Failed, Loading, matches, PageHeader, Person, SearchInput, Toolbar } from "../../../_components/ui";
import SitterDrawer, { KYC_TONE } from "./SitterDrawer";

const STATUSES = ["PENDING", "VERIFIED", "REJECTED"];

const COLUMNS = [
  { key: "name", header: "Người chăm", sort: (row) => row.fullName, cell: (row) => <Person name={row.fullName} sub={row.email} /> },
  { key: "phone", header: "Điện thoại", hide: "md", cell: (row) => row.phone || "—" },
  { key: "place", header: "Khu vực", hide: "lg", cell: (row) => [row.district, row.province].filter(Boolean).join(", ") || "—" },
  { key: "years", header: "Kinh nghiệm", hide: "sm", right: true, sort: (row) => row.experienceYears ?? 0, cell: (row) => `${row.experienceYears} năm` },
  { key: "status", header: "Trạng thái", cell: (row) => <Badge tone={KYC_TONE[row.kycStatus]}>{KYC[row.kycStatus].label}</Badge> },
];

export default function SittersView() {
  const { sitters } = useAdmin();
  const [tab, setTab] = useState("PENDING");
  const [query, setQuery] = useState("");
  const [openId, setOpenId] = useState(null);

  const items = sitters.data;
  const inTab = items?.filter((item) => item.kycStatus === tab) ?? [];
  const shown = inTab.filter((item) => matches(query, [item.fullName, item.email, item.phone, item.district, item.province]));
  const open = items?.find((item) => item.userId === openId);

  let body;
  if (!items) body = sitters.error ? <Failed title="Chưa tải được danh sách hồ sơ" error={sitters.error} onRetry={sitters.reload} /> : <Loading />;
  else if (inTab.length === 0) body = <Empty title={tab === "PENDING" ? "Chưa có ai chờ duyệt" : "Mục này đang trống"} />;
  else if (shown.length === 0) body = <Empty title="Không tìm thấy hồ sơ nào">Thử tên, email hoặc số điện thoại khác.</Empty>;
  else body = <DataTable key={tab} rows={shown} columns={COLUMNS} rowKey={(row) => row.userId} onRowClick={(row) => setOpenId(row.userId)} />;

  return (
    <div className="space-y-4">
      <PageHeader title="Người chăm" description="Bấm vào một hồ sơ để đọc đủ rồi duyệt." onReload={sitters.reload} />
      <Card>
        <Toolbar value={tab} onChange={setTab} tabs={STATUSES.map((status) => ({ value: status, label: KYC[status].label, count: items?.filter((item) => item.kycStatus === status).length }))}>
          <SearchInput value={query} onChange={setQuery} placeholder="Tên, email, số điện thoại" />
        </Toolbar>
        {body}
      </Card>
      {open && <SitterDrawer key={open.userId} application={open} onClose={() => setOpenId(null)} />}
    </div>
  );
}
