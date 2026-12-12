"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { FormError } from "@/components/ui/Form";
import { adminLogin } from "@/lib/api/identity";
import { adminSession } from "@/lib/session";
import { adminButton, INPUT } from "./ui";

const EMPTY = { email: "", password: "" };

export default function AdminLoginForm() {
  const router = useRouter();
  const [values, setValues] = useState(EMPTY);
  const [show, setShow] = useState(false);
  const [formError, setFormError] = useState("");
  const [busy, setBusy] = useState(false);

  const change = (event) => setValues((current) => ({ ...current, [event.target.name]: event.target.value }));

  async function submit(event) {
    event.preventDefault();
    const missing = !values.email.trim() ? "email" : !values.password ? "password" : null;
    if (missing) {
      setFormError(missing === "email" ? "Nhập email quản trị." : "Nhập mật khẩu.");
      event.currentTarget.elements[missing].focus();
      return;
    }

    setFormError("");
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
      <h1 className="text-lg font-extrabold">Đăng nhập quản trị</h1>
      <p className="text-stone-500">Dành cho người vận hành PawMew.</p>

      <form onSubmit={submit} noValidate className="mt-5 space-y-4">
        <label className="block">
          <span className="mb-1 block font-bold">Email</span>
          <input name="email" type="email" autoComplete="username" maxLength={255} value={values.email} onChange={change} className={INPUT} />
        </label>
        <div>
          <label htmlFor="admin-password" className="mb-1 block font-bold">
            Mật khẩu
          </label>
          <div className="flex gap-2">
            <input id="admin-password" name="password" type={show ? "text" : "password"} autoComplete="current-password" value={values.password} onChange={change} className={INPUT} />
            <button type="button" onClick={() => setShow(!show)} aria-pressed={show} className={adminButton()}>
              {show ? "Ẩn" : "Hiện"}
            </button>
          </div>
        </div>
        <FormError message={formError} />
        <button type="submit" disabled={busy} className={`${adminButton("primary")} w-full`}>
          {busy ? "Đang đăng nhập…" : "Đăng nhập"}
        </button>
      </form>

      <p className="mt-4 text-center">
        <Link href="/" className="text-stone-500 underline underline-offset-4 hover:text-stone-900">
          Về trang chủ
        </Link>
      </p>
    </>
  );
}
