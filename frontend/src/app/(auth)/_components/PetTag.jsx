"use client";

import { createContext, useContext, useEffect, useState } from "react";

export const DEFAULT_TAG = "Chào sen";

const TagContext = createContext({ text: DEFAULT_TAG, setText: () => {} });

export function TagProvider({ children }) {
  const [text, setText] = useState(DEFAULT_TAG);
  return <TagContext value={{ text, setText }}>{children}</TagContext>;
}

// Form gọi hook này để đổi chữ trên thẻ; rời trang thì thẻ về chữ mặc định
export function useTagText(text) {
  const { setText } = useContext(TagContext);
  useEffect(() => {
    setText(text);
    return () => setText(DEFAULT_TAG);
  }, [text, setText]);
}

// Thẻ tên đeo cổ của bé, khắc tên người đang đăng ký
export default function PetTag() {
  const { text } = useContext(TagContext);
  const size = text.length > 9 ? "text-sm lg:text-2xl" : "text-lg lg:text-4xl";

  return (
    <div aria-hidden="true" className="mt-3 flex flex-col items-center">
      <div className="flex h-5 w-full items-center border-y-2 border-cocoa bg-pink lg:h-9">
        <div className="w-full border-t-2 border-dashed border-cocoa/40" />
      </div>
      <div className="swing -mt-2 flex flex-col items-center">
        <div className="size-7 rounded-full border-4 border-cocoa lg:size-11" />
        <div className="-mt-2 flex size-28 items-center justify-center rounded-full border-2 border-cocoa bg-white p-1.5 shadow-soft lg:size-48 lg:p-2.5">
          <div className="flex size-full flex-col items-center justify-center rounded-full border-2 border-dashed border-cocoa/30 bg-cream px-1 text-center">
            <span className={`max-w-full font-display leading-tight font-extrabold break-words ${size}`}>{text}</span>
            <span className="text-[10px] font-bold lg:text-sm">sen của bé</span>
          </div>
        </div>
      </div>
    </div>
  );
}
