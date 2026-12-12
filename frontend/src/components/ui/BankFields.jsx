// Ba ô nhập tài khoản ngân hàng nhận tiền. fields = { bank, number, holder }, onChange nhận bản mới.
const INPUT = "h-11 w-full rounded-2xl border-2 border-cocoa/20 bg-white px-4 font-bold outline-none focus:border-cocoa";

export const EMPTY_BANK = { bank: "", number: "", holder: "" };

export default function BankFields({ fields, onChange, disabled }) {
  const set = (name) => (event) => onChange({ ...fields, [name]: event.target.value });
  return (
    <div className="grid gap-2 sm:grid-cols-3">
      <label className="block">
        <span className="mb-1 block pl-1 text-sm font-extrabold">Ngân hàng</span>
        <input value={fields.bank} onChange={set("bank")} disabled={disabled} maxLength={60} autoComplete="off" className={INPUT} />
      </label>
      <label className="block">
        <span className="mb-1 block pl-1 text-sm font-extrabold">Số tài khoản</span>
        <input value={fields.number} onChange={set("number")} disabled={disabled} maxLength={30} inputMode="numeric" autoComplete="off" className={INPUT} />
      </label>
      <label className="block">
        <span className="mb-1 block pl-1 text-sm font-extrabold">Chủ tài khoản</span>
        <input value={fields.holder} onChange={set("holder")} disabled={disabled} maxLength={80} autoComplete="off" className={INPUT} />
      </label>
    </div>
  );
}
