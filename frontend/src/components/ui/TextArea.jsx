"use client";

import { useId } from "react";

export default function TextArea({ label, name, error, ...props }) {
  const id = useId();
  return (
    <div>
      <label htmlFor={id} className="mb-1.5 block pl-1 text-sm font-extrabold">
        {label}
      </label>
      <textarea
        id={id}
        name={name}
        rows={4}
        aria-invalid={Boolean(error)}
        aria-describedby={error ? `${id}-note` : undefined}
        className={`w-full rounded-2xl border-2 bg-white px-4 py-3 outline-none focus:border-cocoa ${error ? "border-alert" : "border-cocoa/20"}`}
        {...props}
      />
      {error && (
        <p id={`${id}-note`} className="mt-1 pl-1 text-sm font-bold text-alert">
          {error}
        </p>
      )}
    </div>
  );
}
