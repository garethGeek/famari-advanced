import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { PermissionGroupDto, RoleDto } from '../models/admin.models';
import { RoleService } from '../services/role.service';

/**
 * Read-only matrix of roles and the permissions identified for them.
 * Permissions are assigned by the seeder and are not enforced by the API yet.
 */
@Component({
  selector: 'app-role-list',
  imports: [PageHeaderComponent, LoadingComponent, HumanizePipe],
  template: `
    <app-page-header title="Roles & Permissions" [breadcrumbs]="[{ label: 'Admin' }, { label: 'Roles' }]" />
    <div class="alert alert-info small">
      <i class="bi bi-info-circle me-1"></i>
      Permissions are identified and attached to roles, but the system does not block access with them yet.
      Only the Admin area is limited to Super Admin and Admin, as in the original system.
    </div>

    @if (loading()) {
      <app-loading />
    } @else {
      <div class="row g-3 mb-3">
        @for (r of roles(); track r.id) {
          <div class="col-sm-6 col-xl-3">
            <div class="card h-100">
              <div class="card-body">
                <div class="d-flex justify-content-between">
                  <h2 class="h6 mb-1">{{ r.displayName }}</h2>
                  <span class="badge text-bg-light border">Level {{ r.level }}</span>
                </div>
                <p class="small text-muted mb-2">{{ r.description }}</p>
                <div class="small"><i class="bi bi-people me-1"></i>{{ r.userCount }} user(s) · {{ r.permissions.length }} permission(s)</div>
              </div>
            </div>
          </div>
        }
      </div>

      <div class="card">
        <div class="card-header">Permission matrix</div>
        <div class="table-responsive">
          <table class="table table-sm table-bordered mb-0 align-middle">
            <thead class="table-light">
              <tr>
                <th>Permission</th>
                @for (r of roles(); track r.id) {
                  <th class="text-center">{{ r.displayName }}</th>
                }
              </tr>
            </thead>
            <tbody>
              @for (g of groups(); track g.module) {
                <tr class="table-secondary">
                  <td [attr.colspan]="roles().length + 1" class="fw-semibold">{{ g.module | humanize }}</td>
                </tr>
                @for (p of g.permissions; track p.id) {
                  <tr>
                    <td>
                      {{ p.displayName }}
                      <code class="small ms-1">{{ p.name }}</code>
                    </td>
                    @for (r of roles(); track r.id) {
                      <td class="text-center">
                        @if (has(r, p.name)) {
                          <i class="bi bi-check-lg text-success" aria-label="Yes"></i>
                        } @else {
                          <span class="text-muted">–</span>
                        }
                      </td>
                    }
                  </tr>
                }
              }
            </tbody>
          </table>
        </div>
      </div>
    }
  `,
})
export class RoleListComponent implements OnInit {
  private readonly roleService = inject(RoleService);
  private readonly notify = inject(NotificationService);

  protected readonly roles = signal<RoleDto[]>([]);
  protected readonly groups = signal<PermissionGroupDto[]>([]);
  protected readonly loading = signal(true);
  private readonly sets = computed(() => new Map(this.roles().map((r) => [r.id, new Set(r.permissions)])));

  ngOnInit(): void {
    let pending = 2;
    const done = () => {
      if (--pending === 0) {
        this.loading.set(false);
      }
    };
    this.roleService.roles().subscribe({
      next: (r) => this.roles.set(r),
      error: (e) => {
        this.notify.httpError(e);
        done();
      },
      complete: done,
    });
    this.roleService.permissions().subscribe({
      next: (g) => this.groups.set(g),
      error: (e) => {
        this.notify.httpError(e);
        done();
      },
      complete: done,
    });
  }

  protected has(role: RoleDto, permission: string): boolean {
    return role.name === 'super_admin' || !!this.sets().get(role.id)?.has(permission);
  }
}
