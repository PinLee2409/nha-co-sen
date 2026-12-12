import Icon from "./Icon";

export default function Stars({ value, className = "size-4" }) {
  return (
    <span role="img" aria-label={`${value} trên 5 sao`} className="inline-flex text-amber-500">
      {[1, 2, 3, 4, 5].map((star) => (
        <Icon key={star} name="star" filled={star <= Math.round(value)} className={className} />
      ))}
    </span>
  );
}

// Điểm trung bình của người chăm, hoặc báo là chưa ai đánh giá
export function RatingSummary({ rating, count, className = "" }) {
  if (!count) return <p className={`text-sm text-cocoa/65 ${className}`}>Chưa có đánh giá</p>;
  return (
    <p className={`flex items-center gap-2 text-sm font-bold ${className}`}>
      <Stars value={Number(rating)} />
      {Number(rating).toLocaleString("vi-VN", { maximumFractionDigits: 1 })} · {count} đánh giá
    </p>
  );
}
