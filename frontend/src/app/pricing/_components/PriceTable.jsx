"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { button } from "@/components/ui/button";
import { EmptyState, PawLoader } from "@/components/ui/States";
import { getAnimalCategories, getPrices } from "@/lib/api/identity";
import { formatMoney, SERVICES } from "@/lib/sitter";

export default function PriceTable() {
  const [attempt, setAttempt] = useState(0);
  const [data, setData] = useState(null);

  useEffect(() => {
    let ignore = false;
    Promise.all([getPrices(), getAnimalCategories()])
      .then(([prices, categories]) => !ignore && setData({ attempt, prices, categories }))
      .catch((error) => !ignore && setData({ attempt, error: error.message }));
    return () => {
      ignore = true;
    };
  }, [attempt]);

  if (data?.attempt !== attempt) return <PawLoader label="Đang tải bảng giá…" />;

  if (data.error) {
    return (
      <EmptyState
        title="Chưa tải được bảng giá"
        action={
          <button type="button" onClick={() => setAttempt((value) => value + 1)} className={button("pink")}>
            Thử lại
          </button>
        }
      >
        {data.error}
      </EmptyState>
    );
  }

  const find = (type, categoryId) => data.prices.find((row) => row.serviceType === type && row.animalCategoryId === categoryId);

  return (
    <>
      {data.prices.length === 0 && (
        <p className="mt-8 rounded-2xl bg-lilac px-4 py-3 font-bold">Chưa có người chăm nào mở dịch vụ. Bạn quay lại sau nha.</p>
      )}
      <div className="mt-8 overflow-x-auto rounded-[28px] border-2 border-cocoa bg-white">
        <table className="w-full border-collapse text-left">
          <caption className="sr-only">Giá thấp nhất theo dịch vụ và loài</caption>
          <thead className="bg-peach">
            <tr>
              <th scope="col" className="px-3 py-3 font-extrabold sm:px-6">Dịch vụ</th>
              {data.categories.map((category) => (
                <th key={category.id} scope="col" className="px-3 py-3 font-extrabold sm:px-6">
                  {category.name}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {Object.entries(SERVICES).map(([type, service]) => (
              <tr key={type} className="border-t-2 border-cocoa/10">
                <th scope="row" className="px-3 py-4 align-top sm:px-6">
                  <span className="block font-extrabold">{service.label}</span>
                  <span className="text-sm font-bold text-cocoa/65">mỗi {service.unit}</span>
                </th>
                {data.categories.map((category) => {
                  const row = find(type, category.id);
                  return (
                    <td key={category.id} className="px-3 py-4 align-top sm:px-6">
                      {row ? (
                        <Link href={`/sitters?service=${type}&animal=${category.id}`} className="group block">
                          <span className="block text-sm font-bold">Từ</span>
                          <span className="block font-extrabold whitespace-nowrap sm:text-lg">{formatMoney(row.minPrice)}</span>
                          <span className="text-sm text-cocoa/65 underline underline-offset-4 group-hover:text-cocoa">{row.sitterCount} người chăm</span>
                        </Link>
                      ) : (
                        <span className="text-sm text-cocoa/65">Chưa có</span>
                      )}
                    </td>
                  );
                })}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
