"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import Field, { PasswordField } from "@/components/ui/Field";
import { FormError, SubmitButton } from "@/components/ui/Form";
import { login } from "@/lib/api/identity";
import { setToken } from "@/lib/session";
import { DEFAULT_TAG, useTagText } from "./PetTag";
import { EMAIL_PATTERN, isPasswordTooLong } from "./shared";

const EMPTY = { email: "", password: "" };

function validate({ email, password }) {
  const errors = {};
  if (!EMAIL_PATTERN.test(email.trim())) errors.email = "Email chưa đúng, ví dụ ban@example.com.";
  if (!password) errors.password = "Nhập mật khẩu.";
  else if (isPasswordTooLong(password)) errors.password = "Mật khẩu dài quá, hãy rút ngắn lại.";
  return errors;
}

export default function LoginForm() {
  const router = useRouter();
  const [values, setValues] = useState(EMPTY);
  const [errors, setErrors] = useState({});
  const [formError, setFormError] = useState("");
  const [busy, setBusy] = useState(false);

  useTagText(DEFAULT_TAG);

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
      const { accessToken } = await login({ email: values.email.trim(), password: values.password });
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
      <h1 className="text-4xl font-extrabold">Đăng nhập</h1>
      <p className="mt-1 text-cocoa/75">Mừng bạn quay lại. Các bé nhắc bạn nãy giờ đó.</p>

      <form onSubmit={submit} noValidate className="mt-6 space-y-4">
        <Field label="Email" name="email" type="email" autoComplete="email" maxLength={255} value={values.email} error={errors.email} onChange={change} />
        <PasswordField autoComplete="current-password" value={values.password} error={errors.password} onChange={change} />
        <FormError message={formError} />
        <SubmitButton busy={busy}>{busy ? "Đang đăng nhập…" : "Đăng nhập"}</SubmitButton>
      </form>

      <p className="mt-6 text-center text-sm">
        Chưa có tài khoản?{" "}
        <Link href="/register" className="font-extrabold underline underline-offset-4">
          Tạo tài khoản
        </Link>
      </p>
    </>
  );
}
