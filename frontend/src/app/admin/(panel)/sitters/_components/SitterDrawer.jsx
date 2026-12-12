"use client";

import { useId, useState } from "react";
import { FormError } from "@/components/ui/Form";
import { approveSitter, rejectSitter } from "@/lib/api/identity";
import { KYC } from "@/lib/sitter";
import { useAdmin } from "../../../_components/adminContext";
import Dialog from "../../../_components/Dialog";
import { adminButton, Badge, Info } from "../../../_components/ui";

export const KYC_TONE = { PENDING: "amber", VERIFIED: "green", REJECTED: "red" };

// Hồ sơ đầy đủ của một người chăm, kèm nút duyệt, từ chối, thu hồi
export default function SitterDrawer({ application, onClose }) {
  const { token, sitters, notify } = useAdmin();
  const [rejecting, setRejecting] = useState(false);
  const [reason, setReason] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const reasonId = useId();
  const status = application.kycStatus;
  const revoking = status === "VERIFIED";
  const place = [application.district, application.province].filter(Boolean).join(", ");

  async function review(rejectReason) {
    setBusy(true);
    setError("");
    try {
      if (rejectReason === null) await approveSitter(token, application.userId);
      else await rejectSitter(token, application.userId, rejectReason);
      notify(`${rejectReason === null ? "Đã duyệt" : revoking ? "Đã thu hồi" : "Đã từ chối"} hồ sơ của ${application.fullName}.`);
      sitters.reload();
      onClose();
    } catch (failure) {
      setError(failure.message);
      setBusy(false);
    }
  }

  const footer = rejecting ? (
    <>
      <button type="button" onClick={() => setRejecting(false)} disabled={busy} className={adminButton()}>
        Thôi
      </button>
      <button type="button" onClick={() => review(reason.trim())} disabled={busy || !reason.trim()} className={adminButton("danger")}>
        {revoking ? "Xác nhận thu hồi" : "Xác nhận từ chối"}
      </button>
    </>
  ) : (
    <>
      {status !== "REJECTED" && (
        <button type="button" onClick={() => setRejecting(true)} disabled={busy} className={adminButton("danger")}>
          {revoking ? "Thu hồi" : "Từ chối"}
        </button>
      )}
      {!revoking && (
        <button type="button" onClick={() => review(null)} disabled={busy} className={adminButton("primary")}>
          Duyệt hồ sơ
        </button>
      )}
    </>
  );

  return (
    <Dialog drawer title={application.fullName} onClose={onClose} footer={footer}>
      <Badge tone={KYC_TONE[status]}>{KYC[status].label}</Badge>
      <dl className="mt-4 grid gap-4 sm:grid-cols-2">
        <Info label="Email">{application.email}</Info>
        <Info label="Số điện thoại">{application.phone}</Info>
        <Info label="Kinh nghiệm">{`${application.experienceYears} năm`}</Info>
        <Info label="Địa chỉ">{[application.addressDetail, place].filter(Boolean).join(", ")}</Info>
        <div className="sm:col-span-2">
          <Info label="Giới thiệu">{application.bio}</Info>
        </div>
        <div className="sm:col-span-2">
          <Info label="Chứng chỉ">{application.certifications}</Info>
        </div>
        {application.kycDocumentUrls.length > 0 && (
          <div className="sm:col-span-2">
            <Info label="Giấy tờ">{application.kycDocumentUrls.join("\n")}</Info>
          </div>
        )}
        {status === "REJECTED" && (
          <div className="sm:col-span-2">
            <Info label="Lý do từ chối">{application.kycRejectionReason}</Info>
          </div>
        )}
      </dl>

      {rejecting && (
        <div className="mt-5">
          <label htmlFor={reasonId} className="mb-1 block font-bold">
            Lý do (người đăng ký sẽ đọc được)
          </label>
          <textarea id={reasonId} autoFocus rows={3} maxLength={1000} value={reason} onChange={(event) => setReason(event.target.value)} className="w-full rounded-md border border-stone-300 px-3 py-2 outline-none focus:border-stone-900 focus:ring-1 focus:ring-stone-900" />
        </div>
      )}
      <div className="mt-3 empty:hidden">
        <FormError message={error} />
      </div>
    </Dialog>
  );
}
