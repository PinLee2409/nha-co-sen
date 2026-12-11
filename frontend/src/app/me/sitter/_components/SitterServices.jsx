"use client";

import { useEffect, useState } from "react";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import { EmptyState, PawLoader } from "@/components/ui/States";
import { deleteMyService, getAnimalCategories, listMyServices } from "@/lib/api/identity";
import ServiceCard from "./ServiceCard";
import ServiceForm from "./ServiceForm";

// Gọi showModal ngay khi hộp thoại được gắn vào trang
const openDialog = (node) => {
  if (node && !node.open) node.showModal();
};

export default function SitterServices({ token, verified }) {
  const [attempt, setAttempt] = useState(0);
  const [data, setData] = useState(null);
  // undefined: đóng form, null: thêm mới, object: đang sửa
  const [editing, setEditing] = useState(undefined);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;
    Promise.all([listMyServices(token), getAnimalCategories()])
      .then(([services, categories]) => !ignore && setData({ attempt, services, categories }))
      .catch((failure) => !ignore && setData({ attempt, error: failure.message }));
    return () => {
      ignore = true;
    };
  }, [token, attempt]);

  const loading = data?.attempt !== attempt;

  function openForm(service) {
    setNotice("");
    setError("");
    setEditing(service);
  }

  function saved(service) {
    const isNew = !data.services.some((item) => item.id === service.id);
    setData({ ...data, services: isNew ? [...data.services, service] : data.services.map((item) => (item.id === service.id ? service : item)) });
    setNotice(isNew ? "Đã thêm dịch vụ." : "Đã lưu dịch vụ.");
    setEditing(undefined);
  }

  async function remove(service) {
    setNotice("");
    setError("");
    try {
      await deleteMyService(token, service.id);
      setData((current) => ({ ...current, services: current.services.filter((item) => item.id !== service.id) }));
      setNotice("Đã xoá dịch vụ.");
    } catch (failure) {
      setError(failure.message);
    }
  }

  return (
    <section className="mt-8">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="text-2xl font-extrabold">Dịch vụ và giá</h2>
        {!loading && data.services?.length > 0 && (
          <button type="button" onClick={() => openForm(null)} className={button("pink", "sm")}>
            Thêm dịch vụ
          </button>
        )}
      </div>
      {!verified && <p className="mt-1 text-sm text-cocoa/65">Bạn cứ soạn trước. Khách chỉ thấy khi hồ sơ được duyệt.</p>}

      <div aria-live="polite">
        {notice && <p className="mt-4 rounded-2xl bg-mint px-4 py-3 text-sm font-extrabold">{notice}</p>}
      </div>
      {error && (
        <div className="mt-4">
          <FormError message={error} />
        </div>
      )}

      {loading ? (
        <PawLoader label="Đang tải dịch vụ…" />
      ) : data.error ? (
        <EmptyState
          title="Chưa tải được dịch vụ"
          action={
            <button type="button" onClick={() => setAttempt((value) => value + 1)} className={button("pink")}>
              Thử lại
            </button>
          }
        >
          {data.error}
        </EmptyState>
      ) : data.services.length === 0 ? (
        <EmptyState
          title="Chưa có dịch vụ nào"
          action={
            <button type="button" onClick={() => openForm(null)} className={button("pink")}>
              Thêm dịch vụ đầu tiên
            </button>
          }
        >
          Chọn việc bạn nhận làm và đặt giá cho từng loài.
        </EmptyState>
      ) : (
        <ul className="mt-4 grid gap-5 sm:grid-cols-2">
          {data.services.map((service) => (
            <li key={service.id}>
              <ServiceCard service={service} onEdit={openForm} onDelete={remove} />
            </li>
          ))}
        </ul>
      )}

      {editing !== undefined && (
        <dialog
          key={editing?.id ?? "new"}
          ref={openDialog}
          onClose={() => setEditing(undefined)}
          aria-labelledby="service-form-title"
          className="m-auto max-h-[90dvh] w-[min(94vw,36rem)] overflow-y-auto rounded-[28px] border-2 border-cocoa bg-cream p-6 text-cocoa backdrop:bg-cocoa/50"
        >
          <h2 id="service-form-title" className="mb-4 text-3xl font-extrabold">
            {editing ? "Sửa dịch vụ" : "Thêm dịch vụ"}
          </h2>
          <ServiceForm service={editing} categories={data.categories} token={token} onSaved={saved} onCancel={() => setEditing(undefined)} />
        </dialog>
      )}
    </section>
  );
}
