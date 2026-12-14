import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';

interface SettingsCard {
  title: string;
  text: string;
  icon: string;
  color: string;
  link: string;
  action: string;
}

/** Settings landing page (PHP settings/index.blade.php). */
@Component({
  selector: 'app-settings-home',
  imports: [RouterLink, PageHeaderComponent],
  template: `
    <app-page-header title="Settings" [breadcrumbs]="[{ label: 'Settings' }]" />
    <div class="card">
      <div class="card-header">System Settings</div>
      <div class="card-body">
        <div class="row g-3">
          @for (c of cards; track c.link) {
            <div class="col-sm-6 col-lg-4">
              <div class="card h-100 text-center">
                <div class="card-body d-flex flex-column align-items-center">
                  <i class="bi fs-1 mb-2" [class]="'bi fs-1 mb-2 bi-' + c.icon + ' text-' + c.color"></i>
                  <h2 class="h5">{{ c.title }}</h2>
                  <p class="text-muted small flex-grow-1">{{ c.text }}</p>
                  <a [routerLink]="c.link" class="btn" [class]="'btn btn-' + c.color"><i class="bi bi-arrow-right me-1"></i>{{ c.action }}</a>
                </div>
              </div>
            </div>
          }
        </div>
      </div>
    </div>
  `,
})
export class SettingsHomeComponent {
  protected readonly cards: SettingsCard[] = [
    { title: 'General Settings', text: 'Company, time zone, currency and date format used by the system.', icon: 'gear-wide-connected', color: 'primary', link: '/settings/general', action: 'Configure' },
    { title: 'User Management', text: 'Manage user accounts, roles and permissions.', icon: 'people', color: 'success', link: '/admin/users', action: 'Manage Users' },
    { title: 'Integrations', text: 'GPS tracking, email, biometric devices and SMS connections.', icon: 'plug', color: 'info', link: '/settings/integrations', action: 'Configure' },
    { title: 'SMS Settings', text: 'Configure SMS notifications and API credentials.', icon: 'chat-dots', color: 'warning', link: '/settings/sms', action: 'Configure SMS' },
    { title: 'User Settings', text: 'Default role, password and session rules for user accounts.', icon: 'person-gear', color: 'secondary', link: '/settings/users', action: 'View' },
  ];
}
