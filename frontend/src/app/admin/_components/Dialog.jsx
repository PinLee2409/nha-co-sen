"use client";

import { useId } from "react";
import Icon from "@/components/ui/Icon";

// Gọi showModal ngay khi hộp thoại được gắn vào trang
const openDialog = (node) => {
  if (node && !node.open) node.showModal();
};

const CENTER = "m-auto max-h-[90dvh] w-[min(94vw,28rem)] rounded-lg border border-stone-200";
// drawer: khung chi tiết nằm sát mép phải
const DRAWER = "my-0 mr-0 ml-auto h-dvh max-h-none w-[min(100vw,30rem)] border-l border-stone-200";

export default function Dialog({ title, onClose, footer, drawer = false, children }) {
  const titleId = useId();
  return (
    <dialog
      ref={openDialog}
      onClose={onClose}
      // Bấm ra nền tối thì đóng
      onClick={(event) => event.target === event.currentTarget && event.currentTarget.close()}
      aria-labelledby={titleId}
      className={`${drawer ? DRAWER : CENTER} overflow-hidden bg-white p-0 text-sm text-stone-900 shadow-2xl backdrop:bg-stone-900/40`}
    >
      <div className={`flex flex-col ${drawer ? "h-full" : "max-h-[90dvh]"}`}>
        <div className="flex items-center justify-between gap-3 border-b border-stone-200 px-5 py-3">
          <h2 id={titleId} className="text-base font-extrabold">
            {title}
          </h2>
          <button type="button" onClick={(event) => event.currentTarget.closest("dialog").close()} aria-label="Đóng" className="grid size-8 cursor-pointer place-items-center rounded-md text-stone-500 hover:bg-stone-100">
            <Icon name="close" className="size-4" />
          </button>
        </div>
        <div className="min-h-0 flex-1 overflow-y-auto px-5 py-4">{children}</div>
        {footer && <div className="flex flex-wrap justify-end gap-2 border-t border-stone-200 bg-stone-50 px-5 py-3">{footer}</div>}
      </div>
    </dialog>
  );
}
