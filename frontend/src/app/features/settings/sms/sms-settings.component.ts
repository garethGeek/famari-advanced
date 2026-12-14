import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { SmsSettingsDto } from '../models/sms-settings.models';
import { SmsSettingsService } from '../services/sms-settings.service';
import { SmsApiTabComponent } from './sms-api-tab.component';
import { SmsNotificationsTabComponent } from './sms-notifications-tab.component';
import { SmsTemplatesTabComponent } from './sms-templates-tab.component';
import { SmsTestTabComponent } from './sms-test-tab.component';

type SmsTab = 'api' | 'notifications' | 'templates' | 'test';

/** SMS integration settings with four tabs (PHP settings/sms.blade.php). */
@Component({
  selector: 'app-sms-settings',
  imports: [RouterLink, PageHeaderComponent, LoadingComponent, SmsApiTabComponent, SmsNotificationsTabComponent, SmsTemplatesTabComponent, SmsTestTabComponent],
  template: `
    <app-page-header title="SMS Integration Settings" subtitle="Configure SMS API credentials and notification preferences" [breadcrumbs]="[{ label: 'Settings', link: '/settings' }, { label: 'SMS' }]">
      <a routerLink="/settings" class="btn btn-light"><i class="bi bi-arrow-left me-1"></i>Back</a>
    </app-page-header>

    <div class="card">
      <div class="card-header pb-0 border-bottom-0">
        <ul class="nav nav-tabs card-header-tabs" role="tablist">
          @for (t of tabs; track t.id) {
            <li class="nav-item" role="presentation">
              <button type="button" class="nav-link" [class.active]="tab() === t.id" role="tab" [attr.aria-selected]="tab() === t.id" (click)="tab.set(t.id)">
                <i class="bi me-1" [class]="'bi me-1 bi-' + t.icon"></i>{{ t.label }}
              </button>
            </li>
          }
        </ul>
      </div>
      <div class="card-body">
        @if (loading()) {
          <app-loading />
        } @else if (settings(); as s) {
          @switch (tab()) {
            @case ('api') {
              <app-sms-api-tab [settings]="s" (saved)="settings.set($event)" />
            }
            @case ('notifications') {
              <app-sms-notifications-tab [settings]="s" (saved)="settings.set($event)" />
            }
            @case ('templates') {
              <app-sms-templates-tab [settings]="s" (saved)="settings.set($event)" />
            }
            @case ('test') {
              <app-sms-test-tab />
            }
          }
        } @else {
          <div class="text-center text-muted py-4">
            <p>The SMS settings could not be loaded.</p>
            <button type="button" class="btn btn-sm btn-outline-primary" (click)="load()">Try again</button>
          </div>
        }
      </div>
    </div>
  `,
})
export class SmsSettingsComponent implements OnInit {
  private readonly smsSettings = inject(SmsSettingsService);
  private readonly notify = inject(NotificationService);

  protected readonly tabs: { id: SmsTab; label: string; icon: string }[] = [
    { id: 'api', label: 'API Settings', icon: 'gear' },
    { id: 'notifications', label: 'Notifications', icon: 'bell' },
    { id: 'templates', label: 'Message Templates', icon: 'file-text' },
    { id: 'test', label: 'Test SMS', icon: 'send' },
  ];
  protected readonly tab = signal<SmsTab>('api');
  protected readonly settings = signal<SmsSettingsDto | null>(null);
  protected readonly loading = signal(true);

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.smsSettings.get().subscribe({
      next: (s) => {
        this.settings.set(s);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the SMS settings.');
      },
    });
  }
}
