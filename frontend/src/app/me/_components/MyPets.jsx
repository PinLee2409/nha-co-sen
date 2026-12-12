"use client";

import { useCallback, useState } from "react";
import { Cat, Dog } from "@/components/art/Mascots";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import Modal from "@/components/ui/Modal";
import { EmptyState, LoadError, PawLoader } from "@/components/ui/States";
import { deletePet, getAnimalCategories, listPets } from "@/lib/api/identity";
import { clearToken } from "@/lib/session";
import { useLoad } from "@/lib/useLoad";
import PetCard from "./PetCard";
import PetForm from "./PetForm";

export default function MyPets({ token }) {
  // Lỗi 401 ở đây không đăng xuất: phiên còn hay hết do API /me ở ProfileView quyết định
  const load = useCallback(() => Promise.all([listPets(token), getAnimalCategories()]).then(([pets, categories]) => ({ pets, categories })), [token]);
  const { loading, data, error: loadError, reload, setData } = useLoad(load);
  // undefined: đóng form, null: thêm mới, object: đang sửa bé đó
  const [editing, setEditing] = useState(undefined);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");

  function openForm(pet) {
    setNotice("");
    setError("");
    setEditing(pet);
  }

  function saved(pet) {
    const isNew = !data.pets.some((item) => item.id === pet.id);
    setData((current) => ({ ...current, pets: isNew ? [...current.pets, pet] : current.pets.map((item) => (item.id === pet.id ? pet : item)) }));
    setNotice(isNew ? `Đã thêm bé ${pet.name}.` : `Đã lưu hồ sơ bé ${pet.name}.`);
    setEditing(undefined);
  }

  async function remove(pet) {
    setNotice("");
    setError("");
    try {
      await deletePet(token, pet.id);
      setData((current) => ({ ...current, pets: current.pets.filter((item) => item.id !== pet.id) }));
      setNotice(`Đã xoá hồ sơ bé ${pet.name}.`);
    } catch (failure) {
      if (failure.status === 401) clearToken();
      else setError(failure.message);
    }
  }

  return (
    <section className="mt-8 rounded-[28px] border-2 border-cocoa/15 bg-white p-6 shadow-soft sm:p-8">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="text-2xl font-extrabold">Bé của tôi</h2>
        {data?.pets.length > 0 && (
          <button type="button" onClick={() => openForm(null)} className={button("pink", "sm")}>
            Thêm bé
          </button>
        )}
      </div>

      <div aria-live="polite">
        {notice && <p className="mt-4 rounded-2xl bg-mint px-4 py-3 text-sm font-extrabold">{notice}</p>}
      </div>
      {error && (
        <div className="mt-4">
          <FormError message={error} />
        </div>
      )}

      {loading ? (
        <PawLoader label="Đang gọi các bé…" />
      ) : loadError ? (
        <LoadError title="Chưa tải được danh sách bé" message={loadError.message} onRetry={reload} />
      ) : data.pets.length === 0 ? (
        <EmptyState
          title="Chưa có bé nào"
          art={
            <div aria-hidden="true" className="flex items-end">
              <Dog className="w-24" />
              <Cat sleepy fur="#dcd0ff" className="w-20" />
            </div>
          }
          action={
            <button type="button" onClick={() => openForm(null)} className={button("pink")}>
              Thêm bé đầu tiên
            </button>
          }
        >
          Thêm hồ sơ để người chăm biết bé ăn gì, dị ứng gì, đã tiêm phòng chưa.
        </EmptyState>
      ) : (
        <ul className="mt-5 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
          {data.pets.map((pet) => (
            <li key={pet.id}>
              <PetCard pet={pet} onEdit={openForm} onDelete={remove} />
            </li>
          ))}
        </ul>
      )}

      {editing !== undefined && (
        <Modal key={editing?.id ?? "new"} title={editing ? `Sửa hồ sơ ${editing.name}` : "Thêm bé mới"} onClose={() => setEditing(undefined)}>
          <PetForm pet={editing} categories={data.categories} token={token} onSaved={saved} onCancel={() => setEditing(undefined)} />
        </Modal>
      )}
    </section>
  );
}
