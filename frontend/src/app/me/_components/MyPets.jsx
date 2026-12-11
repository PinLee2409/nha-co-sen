"use client";

import { useEffect, useState } from "react";
import { Cat, Dog } from "@/components/art/Mascots";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import { EmptyState, PawLoader } from "@/components/ui/States";
import { deletePet, getAnimalCategories, listPets } from "@/lib/api/identity";
import { clearToken } from "@/lib/session";
import PetCard from "./PetCard";
import PetForm from "./PetForm";

// Gọi showModal ngay khi hộp thoại được gắn vào trang
const openDialog = (node) => {
  if (node && !node.open) node.showModal();
};

export default function MyPets({ token }) {
  const [attempt, setAttempt] = useState(0);
  const [data, setData] = useState(null);
  // undefined: đóng form, null: thêm mới, object: đang sửa bé đó
  const [editing, setEditing] = useState(undefined);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;
    Promise.all([listPets(token), getAnimalCategories()])
      .then(([pets, categories]) => !ignore && setData({ attempt, pets, categories }))
      // Không đăng xuất ở đây: phiên còn hay hết do API /me ở ProfileView quyết định
      .catch((failure) => !ignore && setData({ attempt, error: failure.message }));
    return () => {
      ignore = true;
    };
  }, [token, attempt]);

  const loading = data?.attempt !== attempt;

  function openForm(pet) {
    setNotice("");
    setError("");
    setEditing(pet);
  }

  function saved(pet) {
    const isNew = !data.pets.some((item) => item.id === pet.id);
    setData({ ...data, pets: isNew ? [...data.pets, pet] : data.pets.map((item) => (item.id === pet.id ? pet : item)) });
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
        {!loading && data.pets?.length > 0 && (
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
      ) : data.error ? (
        <EmptyState
          title="Chưa tải được danh sách bé"
          action={
            <button type="button" onClick={() => setAttempt((value) => value + 1)} className={button("pink")}>
              Thử lại
            </button>
          }
        >
          {data.error}
        </EmptyState>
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
        <dialog
          key={editing?.id ?? "new"}
          ref={openDialog}
          onClose={() => setEditing(undefined)}
          aria-labelledby="pet-form-title"
          className="m-auto max-h-[90dvh] w-[min(94vw,36rem)] overflow-y-auto rounded-[28px] border-2 border-cocoa bg-cream p-6 text-cocoa backdrop:bg-cocoa/50"
        >
          <h2 id="pet-form-title" className="mb-4 text-3xl font-extrabold">
            {editing ? `Sửa hồ sơ ${editing.name}` : "Thêm bé mới"}
          </h2>
          <PetForm pet={editing} categories={data.categories} token={token} onSaved={saved} onCancel={() => setEditing(undefined)} />
        </dialog>
      )}
    </section>
  );
}
