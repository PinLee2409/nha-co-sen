"use client";

import { useCallback } from "react";
import { listAdminCareLogs } from "@/lib/api/booking";
import { CARE_ACTIVITY, formatDateTime } from "@/lib/booking";
import { useLoad } from "@/lib/useLoad";
import { useAdmin } from "../../../_components/adminContext";
import { Failed, Loading } from "../../../_components/ui";

// Nhật ký người chăm đã ghi, để đối chiếu khi có khiếu nại
export default function DrawerCareLog({ bookingId }) {
  const { token } = useAdmin();
  const load = useCallback(() => listAdminCareLogs(token, bookingId), [token, bookingId]);
  const { loading, data: logs, error, reload } = useLoad(load);

  return (
    <section className="mt-5">
      <h3 className="font-extrabold">Nhật ký chăm bé</h3>
      {loading ? (
        <Loading />
      ) : error ? (
        <Failed title="Chưa tải được nhật ký" error={error} onRetry={reload} />
      ) : logs.length === 0 ? (
        <p className="mt-1 text-stone-500">Người chăm chưa ghi gì.</p>
      ) : (
        <ol className="mt-2 space-y-3 border-l-2 border-stone-200 pl-3">
          {logs.map((log) => (
            <li key={log.id}>
              <p className={`text-xs ${log.activityType === "INCIDENT" ? "font-bold text-red-700" : "text-stone-500"}`}>
                {CARE_ACTIVITY[log.activityType]} · {formatDateTime(log.loggedAt)}
              </p>
              <p className="break-words whitespace-pre-line">{log.description}</p>
            </li>
          ))}
        </ol>
      )}
    </section>
  );
}
