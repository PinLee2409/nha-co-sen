"use client";

import { useState } from "react";
import { button } from "@/components/ui/button";
import Field from "@/components/ui/Field";
import { FormError, SubmitButton } from "@/components/ui/Form";
import { createPet, updatePet } from "@/lib/api/identity";

const control = "w-full rounded-2xl border-2 border-cocoa/20 bg-white px-4 outline-none focus:border-cocoa";

const toValues = (pet, categories) => ({
  animalCategoryId: pet?.animalCategoryId ?? categories[0]?.id ?? "",
  name: pet?.name ?? "",
  breed: pet?.breed ?? "",
  gender: pet?.gender ?? "",
  isNeutered: pet?.isNeutered ?? false,
  birthDate: pet?.birthDate ?? "",
  weightKg: pet?.weightKg ?? "",
  vaccinationStatus: pet?.vaccinationStatus ?? "UNKNOWN",
  medicalNotes: pet?.medicalNotes ?? "",
});

function validate({ name, weightKg, birthDate }) {
  const errors = {};
  if (!name.trim()) errors.name = "Bé tên gì nè?";
  if (weightKg !== "" && !(Number(weightKg) > 0 && Number(weightKg) < 1000)) errors.weightKg = "Cân nặng từ 0,1 đến 999 kg.";
  if (birthDate && birthDate > new Date().toLocaleDateString("en-CA")) errors.birthDate = "Ngày sinh không được ở tương lai.";
  return errors;
}

// pet = null là thêm bé mới
export default function PetForm({ pet, categories, token, onSaved, onCancel }) {
  const [values, setValues] = useState(() => toValues(pet, categories));
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState("");
  const [busy, setBusy] = useState(false);

  // Loài của bé đã ngừng nhận vẫn phải hiện để sửa được
  const options =
    pet && !categories.some((item) => item.id === pet.animalCategoryId)
      ? [...categories, { id: pet.animalCategoryId, name: pet.animalCategoryName }]
      : categories;

  function change(event) {
    const { name, value, type, checked } = event.target;
    setValues((current) => ({ ...current, [name]: type === "checkbox" ? checked : value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  }

  async function submit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const found = validate(values);
    setErrors(found);
    setFormError("");
    const firstInvalid = Object.keys(found)[0];
    if (firstInvalid) {
      form.elements[firstInvalid].focus();
      return;
    }

    const payload = {
      ...values,
      name: values.name.trim(),
      breed: values.breed.trim() || null,
      gender: values.gender || null,
      birthDate: values.birthDate || null,
      weightKg: values.weightKg === "" ? null : Number(values.weightKg),
      medicalNotes: values.medicalNotes.trim() || null,
      // PUT thay toàn bộ, nên giữ lại ảnh cũ
      avatar: pet?.avatar ?? null,
    };

    setBusy(true);
    try {
      onSaved(pet ? await updatePet(token, pet.id, payload) : await createPet(token, payload));
    } catch (error) {
      setFormError(error.message);
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} noValidate className="space-y-4">
      <fieldset>
        <legend className="mb-1.5 pl-1 text-sm font-extrabold">Bé là</legend>
        <div className="flex flex-wrap gap-2">
          {options.map((category) => (
            <label key={category.id} className="cursor-pointer rounded-full border-2 border-cocoa/20 bg-white px-6 py-2 font-extrabold has-checked:border-cocoa has-checked:bg-lilac has-focus-visible:outline-3 has-focus-visible:outline-cocoa">
              <input type="radio" name="animalCategoryId" value={category.id} checked={values.animalCategoryId === category.id} onChange={change} className="sr-only" />
              {category.name}
            </label>
          ))}
        </div>
      </fieldset>

      <div className="grid gap-4 sm:grid-cols-2">
        <Field label="Tên bé" name="name" maxLength={100} value={values.name} error={errors.name} onChange={change} />
        <Field label="Giống" name="breed" maxLength={100} value={values.breed} onChange={change} />
        <label className="block">
          <span className="mb-1.5 block pl-1 text-sm font-extrabold">Giới tính</span>
          <select name="gender" value={values.gender} onChange={change} className={`${control} h-12`}>
            <option value="">Chưa rõ</option>
            <option value="MALE">Đực</option>
            <option value="FEMALE">Cái</option>
          </select>
        </label>
        <label className="block">
          <span className="mb-1.5 block pl-1 text-sm font-extrabold">Tiêm phòng</span>
          <select name="vaccinationStatus" value={values.vaccinationStatus} onChange={change} className={`${control} h-12`}>
            <option value="UNKNOWN">Chưa rõ</option>
            <option value="PARTIAL">Tiêm chưa đủ</option>
            <option value="UP_TO_DATE">Đã tiêm đủ</option>
          </select>
        </label>
        <Field label="Ngày sinh" name="birthDate" type="date" value={values.birthDate} error={errors.birthDate} onChange={change} />
        <Field label="Cân nặng (kg)" name="weightKg" type="number" min="0.1" step="0.1" inputMode="decimal" value={values.weightKg} error={errors.weightKg} onChange={change} />
      </div>

      <label className="flex cursor-pointer items-center gap-3 pl-1 font-bold">
        <input type="checkbox" name="isNeutered" checked={values.isNeutered} onChange={change} className="size-5 accent-cocoa" />
        Đã triệt sản
      </label>

      <label className="block">
        <span className="mb-1.5 block pl-1 text-sm font-extrabold">Sức khỏe, dị ứng, lưu ý</span>
        <textarea name="medicalNotes" rows={3} value={values.medicalNotes} onChange={change} className={`${control} py-3`} placeholder="Ví dụ: dị ứng thịt gà, sợ tiếng máy sấy" />
      </label>

      <FormError message={formError} />
      <div className="flex flex-wrap gap-3">
        <SubmitButton busy={busy} className="">
          {busy ? "Đang lưu…" : pet ? "Lưu thay đổi" : "Thêm bé"}
        </SubmitButton>
        <button type="button" onClick={onCancel} className={button("white")}>
          Thôi
        </button>
      </div>
    </form>
  );
}
