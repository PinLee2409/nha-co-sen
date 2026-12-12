"use client";

import { useCallback, useEffect, useState } from "react";

// Số liệu dùng chung của khu quản trị: tải lại thì giữ số cũ cho tới khi có số mới, để menu không nhấp nháy.
// load phải ổn định (useCallback). refreshKey đổi (chuyển trang) cũng tải lại.
export function useResource(load, refreshKey) {
  const [version, setVersion] = useState(0);
  const [state, setState] = useState({});

  useEffect(() => {
    let ignore = false;
    load()
      .then((data) => !ignore && setState({ data }))
      .catch((error) => !ignore && setState((current) => ({ data: current.data, error })));
    return () => {
      ignore = true;
    };
  }, [load, version, refreshKey]);

  const reload = useCallback(() => setVersion((value) => value + 1), []);
  return { data: state.data, error: state.error, reload };
}
