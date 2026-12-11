import { button } from "./button";

export function FormError({ message }) {
  if (!message) return null;
  return (
    <p role="alert" className="rounded-2xl border-2 border-alert/30 bg-pink/30 px-4 py-3 text-sm font-bold text-alert">
      {message}
    </p>
  );
}

export function SubmitButton({ busy, children, className = "w-full" }) {
  return (
    <button type="submit" disabled={busy} className={`${button("pink")} ${className}`}>
      {children}
    </button>
  );
}
