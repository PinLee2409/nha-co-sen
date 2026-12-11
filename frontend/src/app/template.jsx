// template được dựng lại mỗi lần đổi trang, nên dùng để chuyển trang mềm mại
export default function Template({ children }) {
  return <div className="page-enter flex flex-1 flex-col">{children}</div>;
}
