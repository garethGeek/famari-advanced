import { Routes } from '@angular/router';
import { placeholder } from '../../shared/utils/placeholder-route';

/**
 * The PHP ReportController only returns views (reports.fleet, reports.financial, reports.operational)
 * that do not exist in resources/views, and it has no report logic, so these screens stay placeholders.
 */
const NOTE = 'These reports were not built in the previous system yet (no report screens or logic to port).';

export const REPORT_ROUTES: Routes = [
  placeholder('fleet', 'Fleet & Trip Reports', NOTE),
  placeholder('financial', 'Financial Reports', NOTE),
  placeholder('operational', 'Operational Reports', NOTE),
];
