import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { SmsResultDto, SmsSettingsDto } from '../models/sms-settings.models';
import { SmsSettingsService } from '../services/sms-settings.service';

interface BalanceView {
  ok: boolean;
  message: string;
  rows: { key: string; value: string }[];
  raw: string | null;
}

/**
 * Gateway credentials and balance check. The stored password/token are never shown:
 * the fields start empty and an empty field keeps the stored value.
 */
@Component({
  selector: 'app-sms-api-tab',
  imports: [ReactiveFormsModule, FieldErrorComponent],
  templateUrl: './sms-api-tab.component.html',
})
export class SmsApiTabComponent implements OnInit {
  private readonly smsSettings = inject(SmsSettingsService);
  private readonly notify = inject(NotificationService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly settings = input.required<SmsSettingsDto>();
  readonly saved = output<SmsSettingsDto>();

  protected readonly saving = signal(false);
  protected readonly checking = signal(false);
  protected readonly balance = signal<BalanceView | null>(null);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group({
    baseUrl: ['', [Validators.required, Validators.maxLength(255), Validators.pattern(/^https?:\/\/.+/)]],
    username: ['', [Validators.required, Validators.maxLength(100)]],
    password: ['', Validators.maxLength(100)],
    token: ['', Validators.maxLength(500)],
    senderId: ['', [Validators.required, Validators.maxLength(20)]],
  });

  ngOnInit(): void {
    const s = this.settings();
    this.form.reset({ baseUrl: s.baseUrl ?? '', username: s.username ?? '', password: '', token: '', senderId: s.senderId ?? '' });
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.saving.set(true);
    this.serverErrors.set({});
    this.smsSettings
      .updateApi({
        baseUrl: v.baseUrl.trim(),
        username: v.username.trim(),
        password: v.password ? v.password : null,
        token: v.token.trim() ? v.token.trim() : null,
        senderId: v.senderId.trim(),
      })
      .subscribe({
        next: (r) => {
          this.saving.set(false);
          this.notify.success(r.description);
          this.form.patchValue({ password: '', token: '' });
          this.form.markAsPristine();
          this.saved.emit(r.data);
        },
        error: (err) => {
          this.saving.set(false);
          this.serverErrors.set(fieldErrors(err));
          this.notify.httpError(err);
        },
      });
  }

  protected checkBalance(): void {
    this.checking.set(true);
    this.balance.set(null);
    this.smsSettings.balance().subscribe({
      next: (r) => {
        this.checking.set(false);
        this.balance.set(this.toView(r.status, r.description, r.data));
      },
      error: (err) => {
        this.checking.set(false);
        this.balance.set({ ok: false, message: 'Failed to check balance', rows: [], raw: null });
        this.notify.httpError(err);
      },
    });
  }

  private toView(ok: boolean, description: string, result: SmsResultDto | null): BalanceView {
    if (!ok || !result?.success) {
      return { ok: false, message: description || result?.error || 'Unknown error', rows: [], raw: null };
    }
    const data = result.data;
    if (data && typeof data === 'object' && !Array.isArray(data)) {
      const rows = Object.entries(data as Record<string, unknown>).map(([key, value]) => ({
        key,
        value: typeof value === 'object' ? JSON.stringify(value) : String(value),
      }));
      return { ok: true, message: 'SMS Balance Information', rows, raw: null };
    }
    return { ok: true, message: 'SMS Balance Information', rows: [], raw: typeof data === 'string' ? data : JSON.stringify(data) };
  }
}
