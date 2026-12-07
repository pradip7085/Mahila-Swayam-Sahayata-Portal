import { getStatusBadgeClass } from '../utils/formatters';

export default function StatusBadge({ status }) {
  return (
    <span className={`badge rounded-pill px-3 py-1 fw-semibold ${getStatusBadgeClass(status)}`}>
      {status}
    </span>
  );
}
