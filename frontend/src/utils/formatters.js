const ASSET_BASE = import.meta.env.VITE_ASSET_BASE_URL || '';

export function formatCurrency(value) {
  const num = Number(value || 0);
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 2
  }).format(num);
}

export function formatDate(isoString) {
  if (!isoString) return '-';
  return new Date(isoString).toLocaleDateString('en-IN', {
    day: '2-digit',
    month: 'short',
    year: 'numeric'
  });
}

export function resolveImageUrl(url) {
  if (!url) return '/images/products/placeholder.svg';
  if (url.startsWith('http://') || url.startsWith('https://')) return url;
  if (url.startsWith('/uploads/')) return `${ASSET_BASE}${url}`;
  return url;
}

export function getStatusBadgeClass(status) {
  switch (status) {
    case 'VERIFIED':
    case 'APPROVED':
    case 'DELIVERED':
    case 'PAID':
      return 'bg-success-subtle text-success border border-success-subtle';
    case 'PENDING':
    case 'PLACED':
      return 'bg-warning-subtle text-warning-emphasis border border-warning-subtle';
    case 'CONFIRMED':
    case 'PROCESSING':
    case 'SHIPPED':
    case 'OUT_FOR_DELIVERY':
      return 'bg-info-subtle text-info-emphasis border border-info-subtle';
    case 'REJECTED':
    case 'CANCELLED':
    case 'SUSPENDED':
    case 'FAILED':
      return 'bg-danger-subtle text-danger border border-danger-subtle';
    default:
      return 'bg-secondary-subtle text-secondary';
  }
}

export const ORDER_STEPS = [
  'PLACED',
  'CONFIRMED',
  'PROCESSING',
  'SHIPPED',
  'OUT_FOR_DELIVERY',
  'DELIVERED'
];
