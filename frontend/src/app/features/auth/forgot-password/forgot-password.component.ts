import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { errorMessage } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';

@Component({
  selector: 'app-forgot-password',
  imports: [ReactiveFormsModule, RouterLink, FieldErrorComponent],
  template: `
    <h2 class="h5 mb-2">Forgot your password?</h2>
    <p class="text-muted small">Enter your email and we will send you a link to choose a new password.</p>
    @if (sent()) {
      <div class="alert alert-success small">{{ sent() }}</div>
    }
    @if (error()) {
      <div class="alert alert-danger py-2 small">{{ error() }}</div>
    }
    <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
      <div class="mb-3">
        <label class="form-label" for="email">Email</label>
        <input id="email" type="email" class="form-control" formControlName="email" autocomplete="email" />
        <app-field-error [control]="form.controls.email" label="Email" [tick]="tick()" />
      </div>
      <button type="submit" class="btn btn-primary w-100" [disabled]="busy()">Email reset link</button>
    </form>
    <p class="text-center small mt-3 mb-0"><a routerLink="/login">Back to sign in</a></p>
  `,
})
export class ForgotPasswordComponent {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly auth = inject(AuthService);

  protected readonly form = this.fb.group({ email: ['', [Validators.required, Validators.email]] });
  protected readonly busy = signal(false);
  protected readonly sent = signal('');
  protected readonly error = signal('');
  protected readonly tick = signal(0);

  protected submit(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.busy.set(true);
    this.error.set('');
    this.auth.forgotPassword(this.form.getRawValue().email).subscribe({
      next: (r) => {
        this.busy.set(false);
        this.sent.set(r.description || 'If the email is registered, a reset link has been sent.');
      },
      error: (err) => {
        this.busy.set(false);
        this.error.set(errorMessage(err));
      },
    });
  }
}
