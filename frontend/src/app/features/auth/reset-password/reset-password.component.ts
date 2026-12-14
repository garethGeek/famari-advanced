import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { errorMessage, fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { PASSWORD_HINT, matchFields, passwordValidators } from '../password.validators';

/** Opened from the emailed link: /reset-password?token=...&email=... */
@Component({
  selector: 'app-reset-password',
  imports: [ReactiveFormsModule, RouterLink, FieldErrorComponent],
  template: `
    <h2 class="h5 mb-3">Choose a new password</h2>
    @if (!token) {
      <div class="alert alert-warning small">This reset link is incomplete. Request a new one.</div>
      <a routerLink="/forgot-password" class="btn btn-outline-primary w-100">Request a new link</a>
    } @else {
      @if (error()) {
        <div class="alert alert-danger py-2 small">{{ error() }}</div>
      }
      <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
        <div class="mb-3">
          <label class="form-label" for="email">Email</label>
          <input id="email" type="email" class="form-control" formControlName="email" autocomplete="email" />
          <app-field-error [control]="form.controls.email" label="Email" [server]="serverErrors()['email']" [tick]="tick()" />
        </div>
        <div class="mb-3">
          <label class="form-label" for="password">New password</label>
          <input id="password" type="password" class="form-control" formControlName="password" autocomplete="new-password" />
          <div class="form-text">{{ hint }}</div>
          <app-field-error [control]="form.controls.password" label="Password" [server]="serverErrors()['password']" [tick]="tick()" />
        </div>
        <div class="mb-3">
          <label class="form-label" for="passwordConfirmation">Confirm password</label>
          <input id="passwordConfirmation" type="password" class="form-control" formControlName="passwordConfirmation" autocomplete="new-password" />
          <app-field-error [control]="form.controls.passwordConfirmation" label="Confirmation" [tick]="tick()" />
        </div>
        <button type="submit" class="btn btn-primary w-100" [disabled]="busy()">Reset password</button>
      </form>
    }
  `,
})
export class ResetPasswordComponent {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly notify = inject(NotificationService);
  private readonly params = inject(ActivatedRoute).snapshot.queryParamMap;

  protected readonly hint = PASSWORD_HINT;
  protected readonly token = this.params.get('token') ?? '';
  protected readonly form = this.fb.group(
    {
      email: [this.params.get('email') ?? '', [Validators.required, Validators.email]],
      password: ['', passwordValidators],
      passwordConfirmation: ['', Validators.required],
    },
    { validators: matchFields('password', 'passwordConfirmation') },
  );
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected submit(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.busy.set(true);
    this.error.set('');
    this.auth.resetPassword({ token: this.token, ...this.form.getRawValue() }).subscribe({
      next: () => {
        this.busy.set(false);
        this.notify.success('Your password has been reset. Sign in with the new password.');
        this.router.navigate(['/login']);
      },
      error: (err) => {
        this.busy.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.error.set(errorMessage(err));
      },
    });
  }
}
