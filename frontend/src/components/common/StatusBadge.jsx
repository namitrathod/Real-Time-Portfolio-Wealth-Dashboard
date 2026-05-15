const STATUS_CLASS = {
  PENDING: 'badge-pending',
  SETTLED: 'badge-settled',
  FAILED: 'badge-failed',
  RESERVED: 'badge-pending',
  CANCELLED: 'badge-failed',
};

export default function StatusBadge({ status }) {
  const cls = STATUS_CLASS[status] || 'badge-pending';
  return <span className={`badge ${cls}`}>{status}</span>;
}
