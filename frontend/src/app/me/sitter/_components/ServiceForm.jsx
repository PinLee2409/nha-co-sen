"use client";

import { useState } from "react";
import { button } from "@/components/ui/button";
import Field from "@/components/ui/Field";
import { FormError, SubmitButton } from "@/components/ui/Form";
import TextArea from "@/components/ui/TextArea";
import { createMyService, updateMyService } from "@/lib/api/identity";
import { formatMoney, SERVICES } from "@/lib/sitter";

const toValues = (service, categories) => ({
  serviceType: service?.serviceType ?? "BOARDING",
  animalCategoryId: service?.animalCategoryId ?? categories[0]?.id ?? "",
  basePrice: service?.basePrice ?? "",
  durationMinutes: service?.durationMinutes ?? 60,
  maxPetWeightKg: service?.maxPetWeightKg ?? "",
  description: service?.description ?? "",
  isActive: service?.isActive ?? true,
});

function validate({ serviceType, basePrice, durationMinutes, maxPetWeightKg }) {
  const errors = {};
  const price = Number(basePrice);
  if (basePrice === "" || !Number.isInteger(price) || price < 1000 || price > 100000000) errors.basePrice = "Giá từ 1.000 đến 100.000.000 đồng.";
  const minutes = Number(durationMinutes);
  if (serviceType !== "BOARDING" && (!Number.isInteger(minutes) || minutes < 15 || minutes > 480)) errors.durationMinutes = "Thời lượng từ 15 đến 480 phút.";
  if (maxPetWeightKg !== "" && !(Number(maxPetWeightKg) > 0 && Number(maxPetWeightKg) < 1000)) errors.maxPetWeightKg = "Cân nặng từ 0,1 đến 999 kg.";
  return errors;
}

function Choices({ legend, name, value, options, onChange }) {
  return (
    <fieldset>
      <legend className="mb-1.5 pl-1 text-sm font-extrabold">{legend}</legend>
      <div className="flex flex-wrap gap-2">
        {options.map((option) => (
          <label key={option.id} className="cursor-pointer rounded-full border-2 border-cocoa/20 bg-white px-5 py-2 font-extrabold has-checked:border-cocoa has-checked:bg-lilac has-focus-visible:outline-3 has-focus-visible:outline-cocoa">
            <input type="radio" name={name} value={option.id} checked={value === option.id} onChange={onChange} className="sr-only" />
            {option.name}
          </label>
        ))}
      </div>
    </fieldset>
  );
}

const TYPES = Object.entries(SERVICES).map(([id, { label }]) => ({ id, name: label }));

// service = null là thêm mới
export default function ServiceForm({ service, categories, token, onSaved, onCancel }) {
  const [values, setValues] = useState(() => toValues(service, categories));
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState("");
  const [busy, setBusy] = useState(false);
  const boarding = values.serviceType === "BOARDING";

  // Loài đã ngừng nhận vẫn phải hiện để sửa được
  const animals =
    service && !categories.some((item) => item.id === service.animalCategoryId)
      ? [...categories, { id: service.animalCategoryId, name: service.animalCategoryName }]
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
      serviceType: values.serviceType,
      animalCategoryId: values.animalCategoryId,
      basePrice: Number(values.basePrice),
      durationMinutes: boarding ? null : Number(values.durationMinutes),
      maxPetWeightKg: values.maxPetWeightKg === "" ? null : Number(values.maxPetWeightKg),
      description: values.description.trim() || null,
      isActive: values.isActive,
    };

    setBusy(true);
    try {
      onSaved(service ? await updateMyService(token, service.id, payload) : await createMyService(token, payload));
    } catch (error) {
      setFormError(error.message);
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} noValidate className="space-y-4">
      <Choices legend="Dịch vụ" name="serviceType" value={values.serviceType} options={TYPES} onChange={change} />
      <Choices legend="Nhận loài" name="animalCategoryId" value={values.animalCategoryId} options={animals} onChange={change} />
      <Field
        label={`Giá mỗi ${SERVICES[values.serviceType].unit} (đồng)`}
        name="basePrice"
        type="number"
        min="1000"
        step="1000"
        inputMode="numeric"
        value={values.basePrice}
        error={errors.basePrice}
        hint={values.basePrice ? formatMoney(values.basePrice) : undefined}
        onChange={change}
      />
      <div className="grid gap-4 sm:grid-cols-2">
        {!boarding && (
          <Field label="Thời lượng (phút)" name="durationMinutes" type="number" min="15" max="480" step="15" inputMode="numeric" value={values.durationMinutes} error={errors.durationMinutes} onChange={change} />
        )}
        <Field label="Nhận bé tối đa (kg)" name="maxPetWeightKg" type="number" min="0.1" step="0.1" inputMode="decimal" value={values.maxPetWeightKg} error={errors.maxPetWeightKg} hint="Để trống nếu không giới hạn." onChange={change} />
      </div>
      <TextArea label="Mô tả (nếu có)" name="description" maxLength={1000} value={values.description} onChange={change} placeholder="Ví dụ: bé ở phòng riêng, gửi ảnh mỗi tối" />
      <label className="flex cursor-pointer items-center gap-3 pl-1 font-bold">
        <input type="checkbox" name="isActive" checked={values.isActive} onChange={change} className="size-5 accent-cocoa" />
        Đang nhận dịch vụ này
      </label>

      <FormError message={formError} />
      <div className="flex flex-wrap gap-3">
        <SubmitButton busy={busy} className="">
          {busy ? "Đang lưu…" : service ? "Lưu thay đổi" : "Thêm dịch vụ"}
        </SubmitButton>
        <button type="button" onClick={onCancel} className={button("white")}>
          Thôi
        </button>
      </div>
    </form>
  );
}
