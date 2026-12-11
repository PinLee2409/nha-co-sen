"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import Field, { PasswordField } from "@/components/ui/Field";
import { FormError, SubmitButton } from "@/components/ui/Form";
import { register } from "@/lib/api/identity";
import { shortName } from "@/lib/names";
import { setToken } from "@/lib/session";
import { useTagText } from "./PetTag";
import { EMAIL_PATTERN, isPasswordTooLong } from "./shared";

const EMPTY = { fullName: "", email: "", phone: "", password: "" };

const cleanPhone = (phone) => phone.replace(/[\s.]/g, "");

function validate({ fullName, email, phone, password }) {
  const errors = {};
  if (!fullName.trim()) errors.fullName = "Nhập họ và tên.";
  if (!EMAIL_PATTERN.test(email.trim())) errors.email = "Email chưa đúng, ví dụ ban@example.com.";
  if (phone.trim() && !/^\+?\d{9,15}$/.test(cleanPhone(phone))) errors.phone = "Số điện thoại gồm 9 đến 15 chữ số.";
  if (password.length < 8) errors.password = "Mật khẩu cần ít nhất 8 ký tự.";
  else if (isPasswordTooLong(password)) errors.password = "Mật khẩu dài quá, hãy rút ngắn lại.";
  return errors;
}

export default function RegisterForm() {
  const router = useRouter();
  const [values, setValues] = useState(EMPTY);
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState("");
  const [busy, setBusy] = useState(false);

  useTagText(shortName(values.fullName) || "Tên bạn");

  function change(event) {
    const { name, value } = event.target;
    setValues((current) => ({ ...current, [name]: value }));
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

    setBusy(true);
    try {
      const { accessToken } = await register({
        fullName: values.fullName.trim(),
        email: values.email.trim(),
        phone: cleanPhone(values.phone) || null,
        password: values.password,
      });
      setToken(accessToken);
      setValues(EMPTY);
      router.push("/me");
    } catch (error) {
      setFormError(error.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <h1 className="text-4xl font-extrabold">Tạo tài khoản</h1>
      <p className="mt-1 text-cocoa/75">Vài thông tin thôi, rồi mình làm quen với bé của bạn nha.</p>

      <form onSubmit={submit} noValidate className="mt-6 space-y-4">
        <Field label="Họ và tên" name="fullName" autoComplete="name" maxLength={255} value={values.fullName} error={errors.fullName} onChange={change} />
        <Field label="Email" name="email" type="email" autoComplete="email" maxLength={255} value={values.email} error={errors.email} onChange={change} />
        <Field label="Số điện thoại (không bắt buộc)" name="phone" type="tel" autoComplete="tel" maxLength={20} value={values.phone} error={errors.phone} onChange={change} />
        <PasswordField autoComplete="new-password" hint="Ít nhất 8 ký tự." value={values.password} error={errors.password} onChange={change} />
        <FormError message={formError} />
        <SubmitButton busy={busy}>{busy ? "Đang tạo tài khoản…" : "Tạo tài khoản"}</SubmitButton>
      </form>

      <p className="mt-6 text-center text-sm">
        Có tài khoản rồi?{" "}
        <Link href="/login" className="font-extrabold underline underline-offset-4">
          Đăng nhập
        </Link>
      </p>
    </>
  );
}
