import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { USER_POLICY } from '../settings.constants';

/**
 * User settings (PHP settings/users.blade.php). User accounts are managed in Admin > User Management;
 * the PHP "user defaults" form saved nothing, so this page shows the rules the system applies, read-only.
 */
@Component({
  selector: 'app-user-settings',
  imports: [RouterLink, PageHeaderComponent],
  template: `
    <app-page-header title="User Settings" [breadcrumbs]="[{ label: 'Settings', link: '/settings' }, { label: 'Users' }]">
      <a routerLink="/settings" class="btn btn-light"><i class="bi bi-arrow-left me-1"></i>Back</a>
    </app-page-header>

    <div class="card">
      <div class="card-header">User Default Settings</div>
      <div class="card-body">
        <div class="alert alert-info d-flex flex-wrap align-items-center justify-content-between gap-2">
          <span><i class="bi bi-info-circle me-1"></i><strong>Note:</strong> to add, edit, disable or delete users and change their roles, use User Management in the Admin menu.</span>
          <a routerLink="/admin/users" class="btn btn-sm btn-primary"><i class="bi bi-people me-1"></i>User Management</a>
        </div>
        <p class="text-muted small"><i class="bi bi-lock me-1"></i>The rules below are set in the server configuration and cannot be changed from this page yet.</p>
        <dl class="row detail-list mb-0">
          <dt class="col-sm-4">Default user role</dt>
          <dd class="col-sm-8">{{ policy.defaultRole }} <span class="text-muted small">(given to self-registered users and to users created without a role)</span></dd>
          <dt class="col-sm-4">Password requirements</dt>
          <dd class="col-sm-8">
            <div>{{ policy.passwordRule }}</div>
            <div class="small text-muted">{{ policy.mustChangePassword }}</div>
          </dd>
          <dt class="col-sm-4">Email verification</dt>
          <dd class="col-sm-8">{{ policy.emailVerification }}</dd>
          <dt class="col-sm-4">Session</dt>
          <dd class="col-sm-8">{{ policy.sessionLength }}</dd>
          <dt class="col-sm-4">Account lockout</dt>
          <dd class="col-sm-8">{{ policy.lockout }}</dd>
        </dl>
      </div>
    </div>
  `,
})
export class UserSettingsComponent {
  protected readonly policy = USER_POLICY;
}
