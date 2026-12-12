"use client";

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { button } from "@/components/ui/button";
import { EmptyState, LoadError, PawLoader } from "@/components/ui/States";
import { getAnimalCategories, listSitters } from "@/lib/api/identity";
import { formatMoney, formatPlace, SERVICES } from "@/lib/sitter";
import { RatingSummary } from "@/components/ui/Stars";
import { useLoad } from "@/lib/useLoad";
import Initial from "./Initial";

const load = () => Promise.all([listSitters(), getAnimalCategories()]).then(([sitters, categories]) => ({ sitters, categories }));

function Filter({ label, value, options, onChange }) {
  return (
    <label className="block">
      <span className="mb-1.5 block pl-1 text-sm font-extrabold">{label}</span>
      <select value={value} onChange={(event) => onChange(event.target.value)} className="h-12 w-full cursor-pointer rounded-2xl border-2 border-cocoa/20 bg-white px-4 font-bold outline-none focus:border-cocoa">
        <option value="">Tất cả</option>
        {options.map(([key, text]) => (
          <option key={key} value={key}>
            {text}
          </option>
        ))}
      </select>
    </label>
  );
}

function SitterCard({ sitter, services }) {
  const cheapest = services.reduce((low, item) => (item.basePrice < low.basePrice ? item : low));
  const types = [...new Set(sitter.services.map((item) => item.serviceType))];
  return (
    <Link href={`/sitters/${sitter.id}`} className="flex h-full flex-col rounded-[28px] border-2 border-cocoa/15 bg-white p-5 shadow-soft transition-colors hover:border-cocoa">
      <div className="flex items-center gap-4">
        <Initial name={sitter.fullName} />
        <div className="min-w-0">
          <h2 className="text-xl font-extrabold break-words">{sitter.fullName}</h2>
          <p className="text-sm font-bold text-cocoa/65">{formatPlace(sitter) || "Chưa ghi khu vực"}</p>
        </div>
      </div>
      <RatingSummary rating={sitter.rating} count={sitter.ratingCount} className="mt-3" />
      <p className="mt-1 text-sm font-bold">{sitter.experienceYears} năm chăm thú cưng</p>
      {sitter.bio && <p className="mt-1 line-clamp-3 text-sm break-words text-cocoa/75">{sitter.bio}</p>}
      <ul className="mt-3 flex flex-wrap gap-2">
        {types.map((type) => (
          <li key={type} className={`${SERVICES[type].color} rounded-full px-3 py-1 text-sm font-bold`}>
            {SERVICES[type].label}
          </li>
        ))}
      </ul>
      <p className="mt-auto pt-4">
        <span className="text-sm font-bold">Từ </span>
        <span className="text-2xl font-extrabold">{formatMoney(cheapest.basePrice)}</span>
        <span className="font-bold"> / {SERVICES[cheapest.serviceType].unit}</span>
      </p>
    </Link>
  );
}

export default function SitterList() {
  const router = useRouter();
  const params = useSearchParams();
  const { loading, data, error, reload } = useLoad(load);

  if (loading) return <PawLoader label="Đang tìm người chăm…" />;
  if (error) return <LoadError title="Chưa tải được danh sách" message={error.message} onRetry={reload} />;

  const service = params.get("service") ?? "";
  const animal = params.get("animal") ?? "";
  const province = params.get("province") ?? "";

  function change(name, value) {
    const next = new URLSearchParams(params);
    if (value) next.set(name, value);
    else next.delete(name);
    router.replace(next.size ? `/sitters?${next}` : "/sitters", { scroll: false });
  }

  const provinces = [...new Set(data.sitters.map((sitter) => sitter.province).filter(Boolean))].sort((a, b) => a.localeCompare(b, "vi"));
  const found = data.sitters
    .filter((sitter) => !province || sitter.province === province)
    .map((sitter) => ({
      sitter,
      services: sitter.services.filter((item) => (!service || item.serviceType === service) && (!animal || item.animalCategoryId === animal)),
    }))
    .filter((row) => row.services.length > 0);

  return (
    <>
      <div className="mt-8 grid gap-4 sm:grid-cols-3">
        <Filter label="Dịch vụ" value={service} onChange={(value) => change("service", value)} options={Object.entries(SERVICES).map(([key, item]) => [key, item.label])} />
        <Filter label="Bé nhà bạn" value={animal} onChange={(value) => change("animal", value)} options={data.categories.map((item) => [item.id, item.name])} />
        <Filter label="Tỉnh, thành" value={province} onChange={(value) => change("province", value)} options={provinces.map((name) => [name, name])} />
      </div>
      {found.length === 0 ? (
        <EmptyState
          title="Chưa có người chăm phù hợp"
          action={
            (service || animal || province) && (
              <button type="button" onClick={() => router.replace("/sitters", { scroll: false })} className={button("white")}>
                Bỏ lọc
              </button>
            )
          }
        >
          {data.sitters.length === 0 ? "Chưa có ai mở dịch vụ. Bạn quay lại sau nha." : "Thử đổi bộ lọc xem sao."}
        </EmptyState>
      ) : (
        <ul className="mt-8 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
          {found.map((row) => (
            <li key={row.sitter.id}>
              <SitterCard {...row} />
            </li>
          ))}
        </ul>
      )}
    </>
  );
}
