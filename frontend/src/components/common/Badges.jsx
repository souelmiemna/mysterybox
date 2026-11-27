import { label, PROGRESS_LABELS } from '../../utils/format';

export function DifficultyBadge({ value }) {
  return <span className={`badge badge-${String(value).toLowerCase()}`}>{label(value)}</span>;
}

export function CategoryTag({ value }) {
  return <span className="tag">{label(value)}</span>;
}

/** Rubber-stamp showing the status of a case for the current user. */
export function StatusStamp({ status }) {
  if (!status || status === 'NOT_STARTED') return null;
  const cls = status === 'COMPLETED' ? 'stamp-green' : 'stamp-gold';
  return <span className={`stamp ${cls}`}>{PROGRESS_LABELS[status]}</span>;
}
