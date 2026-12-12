"use client";

import { useState } from "react";
import Icon from "@/components/ui/Icon";
import { adminButton } from "./ui";

// Ẩn bớt cột ít quan trọng trên màn hình hẹp (Tailwind cần tên lớp viết đủ)
const HIDE = { sm: "hidden sm:table-cell", md: "hidden md:table-cell", lg: "hidden lg:table-cell", xl: "hidden xl:table-cell" };
const PAGE_SIZE = 10;

// columns: [{ key, header, cell(row), sort?(row), right?, hide? }]. onRowClick: bấm vào dòng để mở chi tiết.
export default function DataTable({ rows, columns, rowKey, onRowClick }) {
  const [sort, setSort] = useState(null);
  const [page, setPage] = useState(0);

  const by = columns.find((column) => column.key === sort?.key)?.sort;
  const sorted = by
    ? [...rows].sort((a, b) => {
        const [x, y] = [by(a), by(b)];
        const order = typeof x === "string" ? x.localeCompare(y, "vi") : x - y;
        return sort.down ? -order : order;
      })
    : rows;

  const pages = Math.max(1, Math.ceil(sorted.length / PAGE_SIZE));
  const current = Math.min(page, pages - 1);
  const shown = sorted.slice(current * PAGE_SIZE, (current + 1) * PAGE_SIZE);
  const cellClass = (column) => `px-4 py-3 align-middle ${column.right ? "text-right" : "text-left"} ${HIDE[column.hide] ?? ""}`;

  return (
    <>
      <div className="overflow-x-auto">
        <table className="w-full">
          <thead className="border-b border-stone-200 bg-stone-50 text-xs text-stone-500">
            <tr>
              {columns.map((column) => {
                const active = sort?.key === column.key;
                return (
                  <th key={column.key} scope="col" aria-sort={active ? (sort.down ? "descending" : "ascending") : undefined} className={`${cellClass(column)} font-bold whitespace-nowrap`}>
                    {column.sort ? (
                      <button
                        type="button"
                        onClick={() => {
                          setSort({ key: column.key, down: active && !sort.down });
                          setPage(0);
                        }}
                        className="inline-flex cursor-pointer items-center gap-1 font-bold hover:text-stone-900"
                      >
                        {column.header}
                        <Icon name="chevron" className={`size-3.5 ${active ? "text-stone-900" : "opacity-30"} ${active && !sort.down ? "rotate-180" : ""}`} />
                      </button>
                    ) : (
                      column.header
                    )}
                  </th>
                );
              })}
            </tr>
          </thead>
          <tbody className="divide-y divide-stone-100">
            {shown.map((row) => (
              <tr
                key={rowKey(row)}
                // Nút và liên kết trong dòng tự xử lý, không mở chi tiết
                onClick={onRowClick ? (event) => !event.target.closest("button, a") && onRowClick(row) : undefined}
                className={onRowClick ? "cursor-pointer hover:bg-stone-50" : undefined}
              >
                {columns.map((column, index) => (
                  <td key={column.key} className={cellClass(column)}>
                    {/* Cột đầu là nút để mở được bằng bàn phím */}
                    {index === 0 && onRowClick ? (
                      <button type="button" onClick={() => onRowClick(row)} className="cursor-pointer text-left">
                        {column.cell(row)}
                      </button>
                    ) : (
                      column.cell(row)
                    )}
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <div className="flex flex-wrap items-center justify-between gap-2 border-t border-stone-200 px-4 py-2.5 text-xs text-stone-500">
        <p>
          {current * PAGE_SIZE + 1}–{current * PAGE_SIZE + shown.length} trong {sorted.length}
        </p>
        {pages > 1 && (
          <div className="flex gap-2">
            <button type="button" onClick={() => setPage(current - 1)} disabled={current === 0} className={adminButton()}>
              Trước
            </button>
            <button type="button" onClick={() => setPage(current + 1)} disabled={current === pages - 1} className={adminButton()}>
              Sau
            </button>
          </div>
        )}
      </div>
    </>
  );
}
