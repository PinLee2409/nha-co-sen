"use client";

import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import RequireUser from "@/components/auth/RequireUser";
import { button } from "@/components/ui/button";
import Field from "@/components/ui/Field";
import { FormError, SubmitButton } from "@/components/ui/Form";
import { EmptyState, PawLoader } from "@/components/ui/States";
import TextArea from "@/components/ui/TextArea";
import { createBooking } from "@/lib/api/booking";
import { getSitter, listPets } from "@/lib/api/identity";
import { toInstant, today } from "@/lib/booking";
import { formatMoney, SERVICES } from "@/lib/sitter";

const EMPTY = { service: "", petIds: [], date: "", endDate: "", time: "09:00", address: "", district: "", province: "", addressNote: "", note: "" };

export default function BookingForm() {
  const { id } = useParams();
  return (
    <RequireUser message="Đăng nhập để đặt lịch cho bé nha.">
      {({ user, token }) => <Loader key={id} id={id} user={user} token={token} />}
    </RequireUser>
  );
}

function Loader({ id, user, token }) {
  const [attempt, setAttempt] = useState(0);
  const [data, setData] = useState(null);

  useEffect(() => {
    let ignore = false;
    Promise.all([getSitter(id), listPets(token)])
      .then(([sitter, pets]) => !ignore && setData({ attempt, sitter, pets }))
      .catch((error) => !ignore && setData({ attempt, error: error.message }));
    return () => {
      ignore = true;
    };
  }, [id, token, attempt]);

  if (data?.attempt !== attempt) return <PawLoader />;

  if (data.error) {
    return (
      <EmptyState
        title="Chưa đặt lịch được"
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

  if (data.sitter.id === user.id) {
    return <EmptyState title="Đây là hồ sơ của bạn">Bạn không đặt lịch với chính mình được.</EmptyState>;
  }

  if (data.pets.length === 0) {
    return (
      <EmptyState
        title="Thêm hồ sơ cho bé trước đã"
        action={
          <Link href="/me" className={button("pink")}>
            Thêm bé
          </Link>
        }
      >
        Người chăm cần biết bé nhà bạn thế nào.
      </EmptyState>
    );
  }

  return <Form sitter={data.sitter} pets={data.pets} user={user} token={token} />;
}

function Form({ sitter, pets, user, token }) {
  const router = useRouter();
  const types = [...new Set(sitter.services.map((item) => item.serviceType))];
  const [values, setValues] = useState(() => ({ ...EMPTY, service: types[0] }));
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState("");
  const [busy, setBusy] = useState(false);

  const type = types.includes(values.service) ? values.service : types[0];
  const boarding = type === "BOARDING";
  const atHome = type === "WALKING" || type === "DROP_IN";
  const offerFor = (pet) => sitter.services.find((item) => item.serviceType === type && item.animalCategoryId === pet.animalCategoryId);

  // Lý do bé không chọn được với dịch vụ đang xem
  function blocked(pet) {
    const offer = offerFor(pet);
    if (!offer) return `Không nhận ${pet.animalCategoryName.toLowerCase()} cho dịch vụ này`;
    if (offer.maxPetWeightKg && pet.weightKg && pet.weightKg > offer.maxPetWeightKg) return `Chỉ nhận bé tới ${offer.maxPetWeightKg} kg`;
    return null;
  }

  const chosen = pets.filter((pet) => values.petIds.includes(pet.id) && !blocked(pet));
  const nights = boarding && values.date && values.endDate ? Math.round((Date.parse(values.endDate) - Date.parse(values.date)) / 86_400_000) : 0;
  const units = boarding ? Math.max(nights, 0) : 1;
  const total = chosen.reduce((sum, pet) => sum + offerFor(pet).basePrice * units, 0);

  function change(event) {
    const { name, value } = event.target;
    setValues((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
    setFormError("");
  }

  function togglePet(id) {
    setValues((current) => ({
      ...current,
      petIds: current.petIds.includes(id) ? current.petIds.filter((item) => item !== id) : [...current.petIds, id],
    }));
    setFormError("");
  }

  function validate() {
    const found = {};
    if (!values.date) found.date = "Chọn ngày.";
    else if (!values.time) found.time = "Chọn giờ.";
    else if (new Date(toInstant(values.date, values.time)) <= new Date()) found.time = "Giờ này đã qua rồi.";
    if (boarding && !(nights >= 1)) found.endDate = "Ngày đón phải sau ngày gửi.";
    if (atHome) {
      if (!values.address.trim()) found.address = "Người chăm tới đâu?";
      if (!values.district.trim()) found.district = "Quận, huyện nào?";
      if (!values.province.trim()) found.province = "Tỉnh, thành nào?";
    }
    return found;
  }

  async function submit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const found = validate();
    setErrors(found);
    const firstInvalid = Object.keys(found)[0];
    if (firstInvalid) {
      form.elements[firstInvalid].focus();
      return;
    }
    if (chosen.length === 0) {
      setFormError("Chọn ít nhất một bé.");
      return;
    }

    setBusy(true);
    setFormError("");
    try {
      await createBooking(token, {
        sitterId: sitter.id,
        customerNote: values.note.trim() || null,
        details: [
          {
            serviceType: type,
            serviceStartAt: toInstant(values.date, values.time),
            serviceEndAt: boarding ? toInstant(values.endDate, values.time) : null,
            serviceAddress: atHome ? values.address.trim() : null,
            serviceDistrict: atHome ? values.district.trim() : null,
            serviceProvince: atHome ? values.province.trim() : null,
            addressNote: atHome ? values.addressNote.trim() || null : null,
            pets: chosen.map((pet) => ({ petId: pet.id })),
          },
        ],
      });
      // Trang này được giữ lại ở dạng ẩn, nên xoá sẵn cho lần đặt sau
      setValues({ ...EMPTY, service: types[0] });
      setBusy(false);
      router.push("/bookings");
    } catch (error) {
      setFormError(error.message);
      setBusy(false);
    }
  }

  return (
    <>
      <Link href={`/sitters/${sitter.id}`} className="font-extrabold underline underline-offset-4">
        ← Quay lại hồ sơ
      </Link>
      <h1 className="mt-4 text-3xl font-extrabold break-words sm:text-4xl">Đặt lịch với {sitter.fullName}</h1>
      {!user.phone && (
        <p className="mt-4 rounded-2xl bg-pink/30 px-4 py-3 font-bold">
          Bạn cần có số điện thoại để đặt lịch.{" "}
          <Link href="/me" className="underline underline-offset-4">
            Thêm trong hồ sơ
          </Link>
        </p>
      )}
      <form onSubmit={submit} noValidate className="mt-6 space-y-5 rounded-[28px] border-2 border-cocoa/15 bg-white p-6 shadow-soft sm:p-8">
        <label className="block">
          <span className="mb-1.5 block pl-1 text-sm font-extrabold">Dịch vụ</span>
          <select name="service" value={type} onChange={change} className="h-12 w-full cursor-pointer rounded-2xl border-2 border-cocoa/20 bg-white px-4 font-bold outline-none focus:border-cocoa">
            {types.map((key) => (
              <option key={key} value={key}>
                {SERVICES[key].label}
              </option>
            ))}
          </select>
        </label>

        <fieldset>
          <legend className="mb-1.5 pl-1 text-sm font-extrabold">Bé nào?</legend>
          <div className="space-y-2">
            {pets.map((pet) => {
              const reason = blocked(pet);
              const offer = offerFor(pet);
              return (
                <label key={pet.id} className={`flex items-center gap-3 rounded-2xl border-2 border-cocoa/15 px-4 py-3 ${reason ? "bg-cream text-cocoa/65" : "cursor-pointer has-checked:border-cocoa has-checked:bg-mint"}`}>
                  <input type="checkbox" checked={!reason && values.petIds.includes(pet.id)} disabled={Boolean(reason)} onChange={() => togglePet(pet.id)} className="size-5 accent-cocoa" />
                  <span className="min-w-0 flex-1">
                    <span className="block font-extrabold break-words">{pet.name}</span>
                    <span className="block text-sm">{reason ?? `${formatMoney(offer.basePrice)} / ${SERVICES[type].unit}`}</span>
                  </span>
                </label>
              );
            })}
          </div>
        </fieldset>

        <div className="grid gap-4 sm:grid-cols-2">
          <Field label={boarding ? "Ngày gửi" : "Ngày"} name="date" type="date" min={today()} value={values.date} error={errors.date} onChange={change} />
          {boarding && <Field label="Ngày đón" name="endDate" type="date" min={values.date || today()} value={values.endDate} error={errors.endDate} onChange={change} />}
          <Field label={boarding ? "Giờ gửi và đón" : "Giờ bắt đầu"} name="time" type="time" value={values.time} error={errors.time} onChange={change} />
        </div>

        {atHome && (
          <div className="space-y-4">
            <Field label="Địa chỉ nhà bạn" name="address" maxLength={300} value={values.address} error={errors.address} onChange={change} hint="Người chăm chỉ thấy sau khi nhận lịch." />
            <div className="grid gap-4 sm:grid-cols-2">
              <Field label="Quận, huyện" name="district" maxLength={100} value={values.district} error={errors.district} onChange={change} />
              <Field label="Tỉnh, thành" name="province" maxLength={100} value={values.province} error={errors.province} onChange={change} />
            </div>
            <Field label="Chỉ đường (nếu cần)" name="addressNote" maxLength={300} value={values.addressNote} onChange={change} />
          </div>
        )}

        <TextArea label="Dặn người chăm (nếu có)" name="note" maxLength={1000} value={values.note} onChange={change} />

        <div className="flex flex-wrap items-baseline justify-between gap-2 rounded-2xl bg-lilac px-4 py-3">
          <span className="font-extrabold">Tạm tính{boarding && units > 0 ? ` (${units} ngày)` : ""}</span>
          <span className="text-2xl font-extrabold">{formatMoney(total)}</span>
        </div>
        <p className="text-sm text-cocoa/65">Người chăm có 24 giờ để nhận lịch. Chưa phải trả tiền online.</p>
        <FormError message={formError} />
        <SubmitButton busy={busy || !user.phone}>{busy ? "Đang gửi…" : "Gửi yêu cầu đặt lịch"}</SubmitButton>
      </form>
    </>
  );
}
