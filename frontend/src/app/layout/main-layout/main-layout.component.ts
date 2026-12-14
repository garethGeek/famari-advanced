import { Component, computed, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../../core/auth/auth.service';
import { MENU, MenuItem } from '../menu';

@Component({
  selector: 'app-main-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './main-layout.component.html',
  styleUrl: './main-layout.component.scss',
})
export class MainLayoutComponent {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly appName = environment.appName;
  protected readonly year = new Date().getFullYear();
  /** Desktop: collapsed to icons. Mobile: sidebar open as an overlay. */
  protected readonly collapsed = signal(false);
  protected readonly mobileOpen = signal(false);
  protected readonly openGroups = signal<Set<string>>(new Set());

  protected readonly menu = computed(() => {
    // Only role-restricted groups are hidden. Permission codes are not enforced yet.
    this.auth.user();
    return MENU.filter((m) => !m.roles || this.auth.hasRole(...m.roles));
  });

  protected readonly initials = computed(() => {
    const name = this.auth.user()?.name ?? '';
    return name
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((p) => p[0]?.toUpperCase())
      .join('');
  });

  constructor() {
    this.expandActiveGroup(this.router.url);
    this.router.events.pipe(filter((e) => e instanceof NavigationEnd)).subscribe((e) => {
      this.mobileOpen.set(false);
      this.expandActiveGroup((e as NavigationEnd).urlAfterRedirects);
    });
  }

  protected toggleGroup(label: string): void {
    this.openGroups.update((set) => {
      const next = new Set(set);
      if (next.has(label)) {
        next.delete(label);
      } else {
        next.add(label);
      }
      return next;
    });
  }

  protected toggleSidebar(): void {
    if (window.innerWidth < 992) {
      this.mobileOpen.update((v) => !v);
    } else {
      this.collapsed.update((v) => !v);
    }
  }

  protected logout(): void {
    this.auth.logout();
  }

  private expandActiveGroup(url: string): void {
    const group = MENU.find((m) => m.children?.some((c) => c.link && url.startsWith(c.link)));
    if (group) {
      this.openGroups.update((set) => new Set(set).add(group.label));
    }
  }

  protected isGroupActive(item: MenuItem): boolean {
    const url = this.router.url;
    return !!item.children?.some((c) => c.link && url.startsWith(c.link));
  }
}
