import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { FormControl, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { NotificationService } from '../../../core/services/notification.service';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { SMS_NOTIFICATIONS, SmsNotificationMeta, SmsNotificationType, SmsSettingsDto } from '../models/sms-settings.models';
import { SmsSettingsService } from '../services/sms-settings.service';

const MAX_LENGTH = 500;

/** Editable message templates, all required, at most 500 characters (PHP "Message Templates" tab). */
@Component({
  selector: 'app-sms-templates-tab',
  imports: [ReactiveFormsModule, FieldErrorComponent],
  template: `
    <div class="alert alert-info small">
      <strong>Available variables</strong> (written in braces, e.g. <code>{{ '{' }}vehicle{{ '}' }}</code>) are listed under each template.
      They are replaced with the real values when the message is sent.
    </div>
    <form [formGroup]="form" (ngSubmit)="save()" novalidate>
      <div class="row g-4">
        @for (group of groups; track group.key) {
          <div class="col-md-6">
            <h3 class="h6">{{ group.title }}</h3>
            @for (n of group.items; track n.type) {
              <div class="mb-3">
                <label class="form-label required" [for]="'t-' + n.type">{{ n.templateLabel }}</label>
                <textarea class="form-control font-monospace small" [id]="'t-' + n.type" [rows]="n.rows" [formControlName]="n.type"></textarea>
                <div class="d-flex justify-content-between form-text">
                  <span>
                    @for (v of n.variables; track v) {
                      <code class="me-1">{{ '{' + v + '}' }}</code>
                    }
                  </span>
                  <span [class.text-danger]="length(n.type) > max">{{ length(n.type) }}/{{ max }}</span>
                </div>
                <app-field-error [control]="control(n.type)" [label]="n.templateLabel" [tick]="tick()" />
              </div>
            }
          </div>
        }
      </div>
      <button type="submit" class="btn btn-primary" [disabled]="saving()">
        @if (saving()) {
          <span class="spinner-border spinner-border-sm me-1"></span>
        } @else {
          <i class="bi bi-save me-1"></i>
        }
        Update Templates
      </button>
    </form>
  `,
})
export class SmsTemplatesTabComponent implements OnInit {
  private readonly smsSettings = inject(SmsSettingsService);
  private readonly notify = inject(NotificationService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly settings = input.required<SmsSettingsDto>();
  readonly saved = output<SmsSettingsDto>();

  protected readonly max = MAX_LENGTH;
  protected readonly groups: { key: string; title: string; items: SmsNotificationMeta[] }[] = [
    { key: 'maintenance', title: 'Maintenance Templates', items: SMS_NOTIFICATIONS.filter((n) => n.group === 'maintenance') },
    { key: 'trip', title: 'Trip Templates', items: SMS_NOTIFICATIONS.filter((n) => n.group === 'trip') },
  ];
  protected readonly saving = signal(false);
  protected readonly tick = signal(0);
  /** Bumped on every keystroke so the character counters update. */
  private readonly changes = signal(0);

  protected readonly form = this.fb.group(
    Object.fromEntries(
      SMS_NOTIFICATIONS.map((n) => [n.type, this.fb.control('', [Validators.required, Validators.maxLength(MAX_LENGTH)])]),
    ) as Record<SmsNotificationType, FormControl<string>>,
  );

  ngOnInit(): void {
    const templates = this.settings().templates ?? {};
    for (const n of SMS_NOTIFICATIONS) {
      this.control(n.type).setValue(templates[n.type] ?? '');
    }
    this.form.markAsPristine();
    this.form.valueChanges.subscribe(() => this.changes.update((c) => c + 1));
  }

  protected control(type: SmsNotificationType): FormControl<string> {
    return this.form.controls[type];
  }

  protected length(type: SmsNotificationType): number {
    this.changes();
    return this.control(type).value.length;
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.smsSettings.updateTemplates(this.form.getRawValue()).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.form.markAsPristine();
        this.saved.emit(r.data);
      },
      error: (err) => {
        this.saving.set(false);
        this.notify.httpError(err);
      },
    });
  }
}
