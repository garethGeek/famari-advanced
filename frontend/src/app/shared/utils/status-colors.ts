/** Bootstrap color for a status value (any case). Unknown values are grey. */
const COLORS: Record<string, string> = {
  active: 'success', available: 'success', completed: 'success', approved: 'success', paid: 'success',
  delivered: 'success', resolved: 'success', online: 'success', present: 'success', verified: 'success',
  received: 'success', closed: 'secondary', posted: 'success', reconciled: 'success', in_stock: 'success',
  pending: 'warning', scheduled: 'info', draft: 'secondary', submitted: 'info', open: 'info',
  in_progress: 'primary', in_transit: 'primary', on_trip: 'primary', assigned: 'primary', ongoing: 'primary',
  processing: 'primary', ordered: 'primary', partially_paid: 'warning', partial: 'warning', late: 'warning',
  maintenance: 'warning', in_maintenance: 'warning', low_stock: 'warning', overdue: 'danger', on_leave: 'warning',
  pending_manager: 'warning', pending_head: 'warning', manager_approved: 'info', head_approved: 'success',
  rejected: 'danger', cancelled: 'danger', canceled: 'danger', inactive: 'secondary', suspended: 'danger',
  terminated: 'danger', failed: 'danger', absent: 'danger', offline: 'secondary', out_of_stock: 'danger',
  out_of_service: 'danger', retired: 'secondary', disposed: 'secondary', void: 'secondary', expired: 'danger',
  high: 'danger', urgent: 'danger', critical: 'danger', medium: 'warning', low: 'info', normal: 'secondary',
};

export function statusColor(status: string | null | undefined): string {
  if (!status) {
    return 'secondary';
  }
  return COLORS[status.toLowerCase().replace(/[\s-]+/g, '_')] ?? 'secondary';
}
