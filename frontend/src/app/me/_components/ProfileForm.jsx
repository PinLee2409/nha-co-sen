"use client";

import { useState } from "react";
import Field from "@/components/ui/Field";
import { FormError, SubmitButton } from "@/components/ui/Form";
import { updateMe } from "@/lib/api/identity";

const toValues = (user) => ({ fullName: user.fullName ?? "", phone: user.phone ?? "" });

export default function ProfileForm({ user, token, onSaved }) {
  const [values, setValues] = useState(() => toValues(user));
  const [errors, setErrors] = useState({});
  const [status, setStatus] = useState({ type: "idle" });

  function change(event) {
    const { name, value } = event.target;
    setValues((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
    setStatus({ type: "idle" });
  }

  async function submit(event) {
    event.preventDefault();
    const phone = values.phone.replace(/[\s.]/g, "");
    const found = {};
    if (!values.fullName.trim()) found.fullName = "Nhập họ và tên.";
    if (phone && !/^\+?\d{9,15}$/.test(phone)) found.phone = "Số điện thoại gồm 9 đến 15 chữ số.";
    setErrors(found);
    const firstInvalid = Object.keys(found)[0];
    if (firstInvalid) {
      event.currentTarget.elements[firstInvalid].focus();
      return;
    }

    setStatus({ type: "busy" });
    try {
      // PUT thay toàn bộ, nên gửi lại avatarUrl cũ để không bị mất
      const saved = await updateMe(token, { fullName: values.fullName.trim(), phone: phone || null, avatarUrl: user.avatarUrl });
      setValues(toValues(saved));
      setStatus({ type: "success" });
      onSaved(saved);
    } catch (error) {
      setStatus({ type: "error", message: error.message });
    }
  }

  const busy = status.type === "busy";

  return (
    <form onSubmit={submit} noValidate className="space-y-4 rounded-[28px] border-2 border-cocoa/15 bg-white p-6 shadow-soft sm:p-8">
      <h2 className="text-2xl font-extrabold">Thông tin của bạn</h2>
      <Field label="Email" name="email" type="email" value={user.email} readOnly hint="Email dùng để đăng nhập nên không đổi được." />
      <Field label="Họ và tên" name="fullName" autoComplete="name" maxLength={255} value={values.fullName} error={errors.fullName} onChange={change} />
      <Field label="Số điện thoại" name="phone" type="tel" autoComplete="tel" maxLength={20} value={values.phone} error={errors.phone} onChange={change} />
      <FormError message={status.type === "error" ? status.message : ""} />
      <div aria-live="polite">
        {status.type === "success" && (
          <p className="rounded-2xl bg-mint px-4 py-3 text-sm font-extrabold">Đã lưu thay đổi.</p>
        )}
      </div>
      <SubmitButton busy={busy} className="w-full sm:w-auto">
        {busy ? "Đang lưu…" : "Lưu thay đổi"}
      </SubmitButton>
    </form>
  );
}
