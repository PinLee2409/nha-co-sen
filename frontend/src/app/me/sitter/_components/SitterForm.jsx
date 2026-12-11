"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";
import Field from "@/components/ui/Field";
import { FormError, SubmitButton } from "@/components/ui/Form";
import TextArea from "@/components/ui/TextArea";
import { registerSitter, updateMySitter } from "@/lib/api/identity";
import { setToken } from "@/lib/session";

const toValues = (profile) => ({
  bio: profile?.bio ?? "",
  experienceYears: profile?.experienceYears ?? 0,
  certifications: profile?.certifications ?? "",
  province: profile?.province ?? "",
  district: profile?.district ?? "",
  addressDetail: profile?.addressDetail ?? "",
  isAcceptingBookings: profile?.isAcceptingBookings ?? true,
});

function validate({ bio, experienceYears, province, district }) {
  const errors = {};
  if (!bio.trim()) errors.bio = "Viết vài dòng giới thiệu về bạn.";
  const years = Number(experienceYears);
  if (experienceYears === "" || !Number.isInteger(years) || years < 0 || years > 60) errors.experienceYears = "Số năm từ 0 đến 60.";
  if (!province.trim()) errors.province = "Bạn ở tỉnh, thành nào?";
  if (!district.trim()) errors.district = "Bạn ở quận, huyện nào?";
  return errors;
}

export default function SitterForm({ profile, token, onSaved, onChange }) {
  const router = useRouter();
  const [values, setValues] = useState(() => toValues(profile));
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState("");
  const [busy, setBusy] = useState(false);
  // Hồ sơ chưa gửi hoặc bị từ chối thì lưu cũng là gửi duyệt
  const needsReview = !profile || profile.kycStatus === "DRAFT" || profile.kycStatus === "REJECTED";

  function change(event) {
    const { name, value, type, checked } = event.target;
    setValues((current) => ({ ...current, [name]: type === "checkbox" ? checked : value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
    onChange();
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
      bio: values.bio.trim(),
      experienceYears: Number(values.experienceYears),
      certifications: values.certifications.trim() || null,
      province: values.province.trim(),
      district: values.district.trim(),
      addressDetail: values.addressDetail.trim() || null,
      isAcceptingBookings: values.isAcceptingBookings,
      // PUT thay toàn bộ, nên giữ lại phần form này chưa sửa tới
      facilityPhotoUrls: profile?.facilityPhotoUrls ?? [],
      kycDocumentUrls: profile?.kycDocumentUrls ?? [],
      bankName: profile?.bankName ?? null,
      bankNo: profile?.bankNo ?? null,
      bankHolder: profile?.bankHolder ?? null,
    };

    setBusy(true);
    try {
      if (profile) {
        onSaved(await updateMySitter(token, payload));
        setBusy(false);
      } else {
        const result = await registerSitter(token, payload);
        // Vai trò vừa đổi nên phải dùng token mới
        router.push("/me");
        setToken(result.accessToken);
      }
    } catch (error) {
      setFormError(error.message);
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} noValidate className="mt-6 space-y-4 rounded-[28px] border-2 border-cocoa/15 bg-white p-6 shadow-soft sm:p-8">
      <TextArea label="Giới thiệu về bạn" name="bio" value={values.bio} error={errors.bio} onChange={change} placeholder="Bạn đã chăm những bé nào, nhà có sân hay phòng riêng không…" />
      <Field label="Số năm chăm thú cưng" name="experienceYears" type="number" min="0" max="60" inputMode="numeric" value={values.experienceYears} error={errors.experienceYears} onChange={change} />
      <TextArea label="Chứng chỉ, khóa học (nếu có)" name="certifications" value={values.certifications} onChange={change} />
      <div className="grid gap-4 sm:grid-cols-2">
        <Field label="Tỉnh, thành" name="province" maxLength={100} value={values.province} error={errors.province} onChange={change} />
        <Field label="Quận, huyện" name="district" maxLength={100} value={values.district} error={errors.district} onChange={change} />
      </div>
      <Field label="Địa chỉ cụ thể" name="addressDetail" maxLength={300} value={values.addressDetail} onChange={change} hint="Chỉ bạn và quản trị viên xem được." />
      <label className="flex cursor-pointer items-center gap-3 pl-1 font-bold">
        <input type="checkbox" name="isAcceptingBookings" checked={values.isAcceptingBookings} onChange={change} className="size-5 accent-cocoa" />
        Đang nhận lịch gửi bé
      </label>
      {profile?.kycStatus === "VERIFIED" && (
        <p className="pl-1 text-sm text-cocoa/65">Đổi chứng chỉ thì hồ sơ phải được duyệt lại.</p>
      )}
      <FormError message={formError} />
      <SubmitButton busy={busy} className="w-full sm:w-auto">
        {busy ? "Đang gửi…" : needsReview ? "Gửi duyệt" : "Lưu thay đổi"}
      </SubmitButton>
    </form>
  );
}
