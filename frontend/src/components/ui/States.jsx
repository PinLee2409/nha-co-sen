// Trạng thái đang tải và trống dùng chung
import { Paw } from "@/components/art/Doodles";
import { CatFace } from "@/components/art/Mascots";
import { button } from "./button";

export function PawLoader({ label = "Đang tải…" }) {
  return (
    <div role="status" className="flex flex-col items-center gap-3 py-6">
      <div className="flex gap-3 text-cocoa">
        {[0, 1, 2].map((step) => (
          <span key={step} className="paw-load" style={{ animationDelay: `${step * 0.18}s` }}>
            <Paw className="size-7 rotate-12" />
          </span>
        ))}
      </div>
      <p className="text-sm font-bold">{label}</p>
    </div>
  );
}

// Tải lỗi: báo lỗi kèm nút thử lại
export function LoadError({ title, message, onRetry, art }) {
  return (
    <EmptyState
      title={title}
      art={art}
      action={
        <button type="button" onClick={onRetry} className={button("pink")}>
          Thử lại
        </button>
      }
    >
      {message}
    </EmptyState>
  );
}

export function EmptyState({ title, children, action, art }) {
  return (
    <div className="flex flex-col items-center gap-2 px-6 py-8 text-center">
      {art ?? <CatFace sleepy fur="#dcd0ff" className="w-28" />}
      <h3 className="text-xl font-bold">{title}</h3>
      <p className="max-w-sm text-cocoa/75">{children}</p>
      {action && <div className="mt-3">{action}</div>}
    </div>
  );
}
