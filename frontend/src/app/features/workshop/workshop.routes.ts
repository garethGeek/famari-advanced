import { Routes } from '@angular/router';
import { WORKSHOP_JOBCARD_ROUTES } from './jobcard.routes';
import { WORKSHOP_MAINTENANCE_ROUTES } from './maintenance.routes';

export const WORKSHOP_ROUTES: Routes = [...WORKSHOP_JOBCARD_ROUTES, ...WORKSHOP_MAINTENANCE_ROUTES];
