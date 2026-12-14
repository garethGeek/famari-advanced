import { Component, inject, signal } from '@angular/core';
import { formatDate } from '@angular/common';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { NotificationService } from '../../../core/services/notification.service';
import { errorMessage, fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { SmsSettingsService } from '../services/sms-settings.service';

interface QuickTemplate {
  label: string;
  message: () => string;
}

const stamp = (offsetMs: number, pattern: string) => formatDate(Date.now() + offsetMs, pattern, 'en-US');
const HOUR = 3_600_000;

/** Send a test SMS through the saved gateway settings (PHP "Test SMS" tab). */
@Component({
  selector: 'app-sms-test-tab',
  imports: [ReactiveFormsModule, FieldErrorComponent],
  template: `
    <div class="row g-4">
      <div class="col-md-6">
        <h3 class="h6">Send Test SMS</h3>
        <form [formGroup]="form" (ngSubmit)="send()" novalidate>
          <div class="mb-3">
            <label class="form-label required" for="test-phone">Phone Number</label>
            <input id="test-phone" type="tel" class="form-control" formControlName="phoneNumber" placeholder="0712345678" />
            <div class="form-text">Local (0712345678) or international (255712345678) format.</div>
            <app-field-error [control]="form.controls.phoneNumber" label="Phone number" [server]="serverErrors()['phoneNumber']" [tick]="tick()" />
          </div>
          <div class="mb-3">
            <label class="form-label required" for="test-message">Test Message</label>
            <textarea id="test-message" class="form-control" rows="6" formControlName="testMessage" placeholder="Enter your test message here..."></textarea>
            <div class="form-text text-end">{{ form.controls.testMessage.value.length }}/500</div>
            <app-field-error [control]="form.controls.testMessage" label="Message" [server]="serverErrors()['testMessage']" [tick]="tick()" />
          </div>
          <button type="submit" class="btn btn-success" [disabled]="sending()">
            @if (sending()) {
              <span class="spinner-border spinner-border-sm me-1"></span>Sending…
            } @else {
              <i class="bi bi-send me-1"></i>Send Test SMS
            }
          </button>
        </form>
        @if (result(); as r) {
          <div class="alert mt-3 mb-0" [class.alert-success]="r.ok" [class.alert-danger]="!r.ok">{{ r.message }}</div>
        }
      </div>
      <div class="col-md-6">
        <h3 class="h6">Quick Test Templates</h3>
        <div class="list-group">
          @for (t of templates; track t.label) {
            <button type="button" class="list-group-item list-group-item-action" (click)="use(t)">{{ t.label }}</button>
          }
        </div>
      </div>
    </div>
  `,
})
export class SmsTestTabComponent {
  private readonly smsSettings = inject(SmsSettingsService);
  private readonly notify = inject(NotificationService);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly sending = signal(false);
  protected readonly result = signal<{ ok: boolean; message: string } | null>(null);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group({
    phoneNumber: ['', [Validators.required, Validators.maxLength(20)]],
    testMessage: ['', [Validators.required, Validators.maxLength(500)]],
  });

  protected readonly templates: QuickTemplate[] = [
    {
      label: 'Basic Connectivity Test',
      message: () => `FAMARI TEST\n\nThis is a basic connectivity test.\n\nTime: ${stamp(0, 'yyyy-MM-dd HH:mm:ss')}`,
    },
    {
      label: 'Maintenance Assignment',
      message: () =>
        `FAMARI MAINTENANCE ALERT\n\nVehicle: TEST-001\nPriority: High\nDescription: Test maintenance assignment\nScheduled: ${stamp(24 * HOUR, 'yyyy-MM-dd HH:mm')}\n\nPlease log into the system.`,
    },
    {
      label: 'Trip Assignment',
      message: () =>
        `FAMARI TRIP ASSIGNMENT\n\nDriver: Test Driver\nVehicle: TEST-001\nRoute: Dar es Salaam -> Dodoma\nDeparture: ${stamp(HOUR, 'yyyy-MM-dd HH:mm')}\nCustomer: Test Customer\n\nSafe travels!`,
    },
  ];

  protected use(t: QuickTemplate): void {
    this.form.controls.testMessage.setValue(t.message());
  }

  protected send(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.sending.set(true);
    this.result.set(null);
    this.serverErrors.set({});
    this.smsSettings.test({ phoneNumber: v.phoneNumber.trim(), testMessage: v.testMessage }).subscribe({
      next: (r) => {
        this.sending.set(false);
        // The API answers 200 with status=false when the gateway refuses the message
        this.result.set({ ok: r.status && !!r.data?.success, message: r.description });
      },
      error: (err) => {
        this.sending.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.result.set({ ok: false, message: errorMessage(err, 'Failed to send test SMS') });
        this.notify.httpError(err);
      },
    });
  }
}
