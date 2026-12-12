"use client";

import { useCallback, useState } from "react";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import Modal from "@/components/ui/Modal";
import { EmptyState, LoadError, PawLoader } from "@/components/ui/States";
import { deleteMyService, getAnimalCategories, listMyServices } from "@/lib/api/identity";
import { useLoad } from "@/lib/useLoad";
import ServiceCard from "./ServiceCard";
import ServiceForm from "./ServiceForm";

export default function SitterServices({ token, verified }) {
  const load = useCallback(() => Promise.all([listMyServices(token), getAnimalCategories()]).then(([services, categories]) => ({ services, categories })), [token]);
  const { loading, data, error: loadError, reload, setData } = useLoad(load);
  // undefined: đóng form, null: thêm mới, object: đang sửa
  const [editing, setEditing] = useState(undefined);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");

  function openForm(service) {
    setNotice("");
    setError("");
    setEditing(service);
  }

  function saved(service) {
    const isNew = !data.services.some((item) => item.id === service.id);
    setData((current) => ({ ...current, services: isNew ? [...current.services, service] : current.services.map((item) => (item.id === service.id ? service : item)) }));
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
        {data?.services.length > 0 && (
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
      ) : loadError ? (
        <LoadError title="Chưa tải được dịch vụ" message={loadError.message} onRetry={reload} />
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
        <Modal key={editing?.id ?? "new"} title={editing ? "Sửa dịch vụ" : "Thêm dịch vụ"} onClose={() => setEditing(undefined)}>
          <ServiceForm service={editing} categories={data.categories} token={token} onSaved={saved} onCancel={() => setEditing(undefined)} />
        </Modal>
      )}
    </section>
  );
}
