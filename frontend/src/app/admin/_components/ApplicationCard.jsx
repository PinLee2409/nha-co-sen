"use client";

import { useId, useState } from "react";
import { button } from "@/components/ui/button";

function Detail({ label, children }) {
  return (
    <div>
      <dt className="text-sm font-extrabold text-cocoa/65">{label}</dt>
      <dd className="break-words whitespace-pre-line">{children || "Chưa điền"}</dd>
    </div>
  );
}

export default function ApplicationCard({ application, onReview }) {
  const [rejecting, setRejecting] = useState(false);
  const [reason, setReason] = useState("");
  const [busy, setBusy] = useState(false);
  const reasonId = useId();
  const status = application.kycStatus;
  const revoking = status === "VERIFIED";

  async function send(value) {
    setBusy(true);
    await onReview(application, value);
    setBusy(false);
  }

  return (
    <article className="rounded-[28px] border-2 border-cocoa/15 bg-white p-6 shadow-soft">
      <h2 className="text-2xl font-extrabold break-words">{application.fullName}</h2>
      <p className="text-sm font-bold break-words">
        {application.email} · {application.phone || "chưa có số điện thoại"}
      </p>

      <dl className="mt-4 grid gap-4 sm:grid-cols-2">
        <Detail label="Giới thiệu">{application.bio}</Detail>
        <Detail label="Chứng chỉ">{application.certifications}</Detail>
        <Detail label="Kinh nghiệm">{`${application.experienceYears} năm`}</Detail>
        <Detail label="Địa chỉ">{[application.addressDetail, application.district, application.province].filter(Boolean).join(", ")}</Detail>
        {application.kycDocumentUrls.length > 0 && <Detail label="Giấy tờ">{application.kycDocumentUrls.join("\n")}</Detail>}
        {status === "REJECTED" && <Detail label="Lý do từ chối">{application.kycRejectionReason}</Detail>}
      </dl>

      {rejecting ? (
        <form
          className="mt-5"
          onSubmit={(event) => {
            event.preventDefault();
            send(reason.trim());
          }}
        >
          <label htmlFor={reasonId} className="mb-1.5 block pl-1 text-sm font-extrabold">
            Lý do (người đăng ký sẽ đọc được)
          </label>
          <textarea
            id={reasonId}
            autoFocus
            rows={3}
            maxLength={1000}
            value={reason}
            onChange={(event) => setReason(event.target.value)}
            className="w-full rounded-2xl border-2 border-cocoa/20 bg-white px-4 py-3 outline-none focus:border-cocoa"
          />
          <div className="mt-3 flex flex-wrap gap-3">
            <button type="submit" disabled={busy || !reason.trim()} className={button("pink", "sm")}>
              {revoking ? "Thu hồi" : "Từ chối"}
            </button>
            <button type="button" onClick={() => setRejecting(false)} disabled={busy} className={button("white", "sm")}>
              Thôi
            </button>
          </div>
        </form>
      ) : (
        <div className="mt-5 flex flex-wrap gap-3">
          {!revoking && (
            <button type="button" onClick={() => send(null)} disabled={busy} aria-label={`Duyệt ${application.fullName}`} className={button("mint", "sm")}>
              Duyệt
            </button>
          )}
          {status !== "REJECTED" && (
            <button type="button" onClick={() => setRejecting(true)} disabled={busy} aria-label={`${revoking ? "Thu hồi" : "Từ chối"} ${application.fullName}`} className={button("white", "sm")}>
              {revoking ? "Thu hồi" : "Từ chối"}
            </button>
          )}
        </div>
      )}
    </article>
  );
}
