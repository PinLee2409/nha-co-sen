"use client";

import { useEffect, useState } from "react";

// Tải dữ liệu cho một phần màn hình.
// load là hàm trả về Promise; đầu vào đổi thì tải lại, nên ở nơi gọi phải bọc useCallback (hoặc khai ngoài component).
// loading: đang chờ lượt mới nhất. error: lỗi nguyên bản (dùng .message, .status). reload: thử lại.
// setData(cũ => mới): sửa dữ liệu tại chỗ, ví dụ sau khi thêm hay xoá một dòng.
export function useLoad(load) {
  const [attempt, setAttempt] = useState(0);
  const [result, setResult] = useState(null);

  useEffect(() => {
    let ignore = false;
    load()
      .then((data) => !ignore && setResult({ load, attempt, data }))
      .catch((error) => !ignore && setResult({ load, attempt, error }));
    return () => {
      ignore = true;
    };
  }, [load, attempt]);

  const loading = result === null || result.load !== load || result.attempt !== attempt;
  return {
    loading,
    data: loading ? undefined : result.data,
    error: loading ? undefined : result.error,
    reload: () => setAttempt((value) => value + 1),
    setData: (update) => setResult((current) => (current && !current.error ? { ...current, data: update(current.data) } : current)),
  };
}
