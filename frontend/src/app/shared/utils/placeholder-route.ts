import { Route } from '@angular/router';

/** Route to the "not built yet" page. Replace with the real component when the screen exists. */
export function placeholder(path: string, title: string, note?: string): Route {
  return {
    path,
    title,
    data: { title, note },
    loadComponent: () => import('../components/placeholder-page/placeholder-page.component').then((m) => m.PlaceholderPageComponent),
  };
}
