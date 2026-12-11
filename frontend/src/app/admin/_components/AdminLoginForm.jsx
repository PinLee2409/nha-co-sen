"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import Field, { PasswordField } from "@/components/ui/Field";
import { FormError, SubmitButton } from "@/components/ui/Form";
import { adminLogin } from "@/lib/api/identity";
import { adminSession } from "@/lib/session";

const EMPTY = { email: "", password: "" };

export default function AdminLoginForm() {
  const router = useRouter();
  const [values, setValues] = useState(EMPTY);
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState("");
  const [busy, setBusy] = useState(false);

  function change(event) {
    const { name, value } = event.target;
    setValues((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  }

  async function submit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const found = {};
    if (!values.email.trim()) found.email = "Nhập email quản trị.";
    if (!values.password) found.password = "Nhập mật khẩu.";
    setErrors(found);
    setFormError("");
    const firstInvalid = Object.keys(found)[0];
    if (firstInvalid) {
      form.elements[firstInvalid].focus();
      return;
    }

    setBusy(true);
    try {
      const { accessToken } = await adminLogin({ email: values.email.trim(), password: values.password });
      adminSession.setToken(accessToken);
      setValues(EMPTY);
      router.push("/admin");
    } catch (error) {
      setFormError(error.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <h1 className="mt-6 text-3xl font-extrabold">Đăng nhập quản trị</h1>
      <p className="mt-1 text-cocoa/75">Dành cho người vận hành PawMew.</p>

      <form onSubmit={submit} noValidate className="mt-6 space-y-4">
        <Field label="Email" name="email" type="email" autoComplete="username" maxLength={255} value={values.email} error={errors.email} onChange={change} />
        <PasswordField autoComplete="current-password" value={values.password} error={errors.password} onChange={change} />
        <FormError message={formError} />
        <SubmitButton busy={busy}>{busy ? "Đang đăng nhập…" : "Đăng nhập"}</SubmitButton>
      </form>

      <p className="mt-6 text-center text-sm">
        <Link href="/" className="font-extrabold underline underline-offset-4">
          Về trang chủ
        </Link>
      </p>
    </>
  );
}
