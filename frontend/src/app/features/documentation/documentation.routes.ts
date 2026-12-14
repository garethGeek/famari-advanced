import { ActivatedRouteSnapshot, Routes } from '@angular/router';
import { findDocSection } from './doc-sections';

/** Help pages (PHP resources/views/documentation/index, section and sections/*). */
export const DOCUMENTATION_ROUTES: Routes = [
  { path: '', pathMatch: 'full', title: 'Documentation', loadComponent: () => import('./documentation-index/documentation-index.component').then((m) => m.DocumentationIndexComponent) },
  {
    path: ':section',
    title: (route: ActivatedRouteSnapshot) => findDocSection(route.paramMap.get('section'))?.title ?? 'Documentation',
    loadComponent: () => import('./documentation-section/documentation-section.component').then((m) => m.DocumentationSectionComponent),
  },
];
