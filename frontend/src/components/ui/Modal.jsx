"use client";

import { useId } from "react";

// Gọi showModal ngay khi hộp thoại được gắn vào trang
const openDialog = (node) => {
  if (node && !node.open) node.showModal();
};

export default function Modal({ title, onClose, children }) {
  const titleId = useId();
  return (
    <dialog
      ref={openDialog}
      onClose={onClose}
      aria-labelledby={titleId}
      className="m-auto max-h-[90dvh] w-[min(94vw,36rem)] overflow-y-auto rounded-[28px] border-2 border-cocoa bg-cream p-6 text-cocoa backdrop:bg-cocoa/50"
    >
      <h2 id={titleId} className="mb-4 text-3xl font-extrabold">
        {title}
      </h2>
      {children}
    </dialog>
  );
}
