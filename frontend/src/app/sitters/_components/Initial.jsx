// Chữ cái đầu của tên gọi (từ cuối trong tên tiếng Việt), thay cho ảnh đại diện
export default function Initial({ name, className = "size-14 text-2xl" }) {
  const word = name.trim().split(/\s+/).at(-1) ?? "";
  return (
    <span aria-hidden="true" className={`${className} grid shrink-0 place-items-center rounded-[45%_55%_50%_50%] border-2 border-cocoa bg-white font-display font-extrabold uppercase`}>
      {word.charAt(0)}
    </span>
  );
}
