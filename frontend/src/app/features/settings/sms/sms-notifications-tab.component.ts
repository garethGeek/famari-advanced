import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { NotificationService } from '../../../core/services/notification.service';
import { SMS_NOTIFICATIONS, SmsNotificationType, SmsSettingsDto } from '../models/sms-settings.models';
import { SmsSettingsService } from '../services/sms-settings.service';

/** On/off switch per automatic SMS notification (PHP "Notifications" tab). */
@Component({
  selector: 'app-sms-notifications-tab',
  template: `
    <div class="row g-4">
      @for (group of groups; track group.key) {
        <div class="col-md-6">
          <h3 class="h6">{{ group.title }}</h3>
          @for (n of group.items; track n.type) {
            <div class="form-check form-switch mb-2">
              <input class="form-check-input" type="checkbox" role="switch" [id]="'n-' + n.type" [checked]="values()[n.type]" (change)="toggle(n.type, $any($event.target).checked)" />
              <label class="form-check-label" [for]="'n-' + n.type">{{ n.switchLabel }}</label>
            </div>
          }
        </div>
      }
    </div>
    <button type="button" class="btn btn-primary mt-3" (click)="save()" [disabled]="saving()">
      @if (saving()) {
        <span class="spinner-border spinner-border-sm me-1"></span>
      } @else {
        <i class="bi bi-save me-1"></i>
      }
      Update Notification Settings
    </button>
  `,
})
export class SmsNotificationsTabComponent implements OnInit {
  private readonly smsSettings = inject(SmsSettingsService);
  private readonly notify = inject(NotificationService);

  readonly settings = input.required<SmsSettingsDto>();
  readonly saved = output<SmsSettingsDto>();

  protected readonly groups = [
    { key: 'maintenance', title: 'Maintenance Notifications', items: SMS_NOTIFICATIONS.filter((n) => n.group === 'maintenance') },
    { key: 'trip', title: 'Trip Notifications', items: SMS_NOTIFICATIONS.filter((n) => n.group === 'trip') },
  ];
  protected readonly values = signal<Record<SmsNotificationType, boolean>>({} as Record<SmsNotificationType, boolean>);
  protected readonly saving = signal(false);

  ngOnInit(): void {
    const current = this.settings().notifications ?? {};
    const values = {} as Record<SmsNotificationType, boolean>;
    for (const n of SMS_NOTIFICATIONS) {
      values[n.type] = !!current[n.type];
    }
    this.values.set(values);
  }

  protected toggle(type: SmsNotificationType, checked: boolean): void {
    this.values.update((v) => ({ ...v, [type]: checked }));
  }

  protected save(): void {
    this.saving.set(true);
    this.smsSettings.updateNotifications(this.values()).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.saved.emit(r.data);
      },
      error: (err) => {
        this.saving.set(false);
        this.notify.httpError(err);
      },
    });
  }
}
