/**
 * UC22: a rating from 1 to 5.
 */
export default function RatingSelect({ label, value, onChange }) {
  return (
    <select
      className="select"
      aria-label={label}
      required
      value={value}
      onChange={(event) => onChange(event.target.value)}
    >
      <option value="">—</option>
      {[1, 2, 3, 4, 5].map((rating) => (
        <option key={rating} value={rating}>
          {rating}
        </option>
      ))}
    </select>
  );
}
