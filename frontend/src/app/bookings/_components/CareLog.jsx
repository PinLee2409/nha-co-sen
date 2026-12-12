"use client";

import { useCallback, useEffect, useId, useRef, useState } from "react";
import { button } from "@/components/ui/button";
import { FormError } from "@/components/ui/Form";
import { addCareLog, listCareLogs } from "@/lib/api/booking";
import { CARE_ACTIVITY, formatDateTime } from "@/lib/booking";

// Đang chăm thì hỏi lại server sau mỗi khoảng này để khách thấy tin mới
const REFRESH_MS = 20_000;
const SITTER_CHOICES = ["FEED", "WALK", "PLAY", "MEDICATION", "HEALTH_NOTE", "INCIDENT"];

// Nhật ký chăm bé, trình bày như khung chat một chiều. live: đơn đang chăm
export default function CareLog({ bookingId, token, forSitter, live }) {
  const [open, setOpen] = useState(live);

  return (
    <div className="mt-3">
      <button type="button" onClick={() => setOpen(!open)} aria-expanded={open} className={button("white", "sm")}>
        {open ? "Ẩn nhật ký" : "Nhật ký chăm bé"}
      </button>
      {open && <Thread bookingId={bookingId} token={token} forSitter={forSitter} live={live} />}
    </div>
  );
}

function Thread({ bookingId, token, forSitter, live }) {
  const [logs, setLogs] = useState(null);
  const [failed, setFailed] = useState("");
  const list = useRef(null);

  const load = useCallback(
    () =>
      listCareLogs(token, bookingId)
        .then((data) => {
          setLogs(data);
          setFailed("");
        })
        .catch((error) => setFailed(error.message)),
    [token, bookingId],
  );

  useEffect(() => {
    load();
    if (!live) return;
    const timer = setInterval(load, REFRESH_MS);
    return () => clearInterval(timer);
  }, [load, live]);

  // Có tin mới thì cuộn xuống cuối
  const count = logs?.length;
  useEffect(() => {
    if (list.current) list.current.scrollTop = list.current.scrollHeight;
  }, [count]);

  return (
    <div className="mt-3 rounded-2xl bg-cream p-3">
      {failed && !logs && (
        <p role="alert" className="text-sm">
          {failed}{" "}
          <button type="button" onClick={load} className="cursor-pointer font-extrabold underline underline-offset-4">
            Thử lại
          </button>
        </p>
      )}
      {!failed && !logs && <p className="text-sm text-cocoa/65">Đang tải nhật ký…</p>}
      {logs?.length === 0 && (
        <p className="text-sm text-cocoa/65">{forSitter ? (live ? "Chưa có gì. Gửi cập nhật đầu tiên cho khách yên tâm nha." : "Đơn này không có cập nhật nào.") : live ? "Người chăm chưa gửi cập nhật nào." : "Đơn này không có cập nhật nào."}</p>
      )}
      {logs?.length > 0 && (
        <ol ref={list} aria-live="polite" className="max-h-80 space-y-2 overflow-y-auto">
          {logs.map((log) => (
            <li key={log.id} className={`flex ${forSitter ? "justify-end" : "justify-start"}`}>
              <div className={`max-w-[85%] rounded-2xl border-2 px-3 py-2 ${log.activityType === "INCIDENT" ? "border-alert bg-white" : forSitter ? "border-cocoa/15 bg-peach" : "border-cocoa/15 bg-white"}`}>
                <p className={`text-xs font-extrabold ${log.activityType === "INCIDENT" ? "text-alert" : "text-cocoa/65"}`}>
                  {CARE_ACTIVITY[log.activityType]} · {formatDateTime(log.loggedAt)}
                </p>
                <p className="text-sm break-words whitespace-pre-line">{log.description}</p>
              </div>
            </li>
          ))}
        </ol>
      )}
      {forSitter && live && <Composer bookingId={bookingId} token={token} onSent={(log) => setLogs((current) => [...(current ?? []).filter((old) => old.id !== log.id), log])} />}
    </div>
  );
}

function Composer({ bookingId, token, onSent }) {
  const [type, setType] = useState("FEED");
  const [text, setText] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const name = useId();

  async function send(event) {
    event.preventDefault();
    if (busy || !text.trim()) return;
    setBusy(true);
    setError("");
    try {
      onSent(await addCareLog(token, bookingId, { activityType: type, description: text }));
      setText("");
    } catch (failure) {
      setError(failure.message);
    }
    setBusy(false);
  }

  return (
    <form onSubmit={send} className="mt-3 border-t-2 border-cocoa/10 pt-3">
      <fieldset className="flex flex-wrap gap-1.5">
        <legend className="sr-only">Loại cập nhật</legend>
        {SITTER_CHOICES.map((choice) => (
          <label key={choice} className={`cursor-pointer rounded-full border-2 px-3 py-0.5 text-sm font-bold has-focus-visible:outline-3 has-focus-visible:outline-cocoa ${type === choice ? "border-cocoa bg-pink" : "border-cocoa/20 bg-white"}`}>
            <input type="radio" name={name} value={choice} checked={type === choice} onChange={() => setType(choice)} className="sr-only" />
            {CARE_ACTIVITY[choice]}
          </label>
        ))}
      </fieldset>
      <div className="mt-2 flex items-end gap-2">
        <textarea
          value={text}
          onChange={(event) => setText(event.target.value)}
          // Enter để gửi, Shift+Enter xuống dòng; bỏ qua Enter lúc bộ gõ đang ghép chữ
          onKeyDown={(event) => {
            if (event.key === "Enter" && !event.shiftKey && !event.nativeEvent.isComposing) send(event);
          }}
          rows={2}
          maxLength={500}
          aria-label="Nội dung cập nhật"
          placeholder="Bé đang thế nào?"
          className="min-w-0 flex-1 rounded-2xl border-2 border-cocoa/20 bg-white px-4 py-2 text-sm outline-none focus:border-cocoa"
        />
        <button type="submit" disabled={busy || !text.trim()} className={button("pink", "sm")}>
          {busy ? "Đang gửi…" : "Gửi"}
        </button>
      </div>
      <p className="mt-1 text-xs text-cocoa/65">Khách đọc được ngay. Gửi rồi không sửa được.</p>
      <div className="mt-2 empty:hidden">
        <FormError message={error} />
      </div>
    </form>
  );
}
