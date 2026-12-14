import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { errorMessage, fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { PASSWORD_HINT, matchFields, passwordValidators } from '../password.validators';

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink, FieldErrorComponent],
  template: `
    <h2 class="h5 mb-3">Create an account</h2>
    @if (error()) {
      <div class="alert alert-danger py-2 small">{{ error() }}</div>
    }
    <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
      <div class="mb-3">
        <label class="form-label required" for="name">Full name</label>
        <input id="name" class="form-control" formControlName="name" autocomplete="name" />
        <app-field-error [control]="form.controls.name" label="Name" [server]="serverErrors()['name']" [tick]="tick()" />
      </div>
      <div class="mb-3">
        <label class="form-label required" for="email">Email</label>
        <input id="email" type="email" class="form-control" formControlName="email" autocomplete="email" />
        <app-field-error [control]="form.controls.email" label="Email" [server]="serverErrors()['email']" [tick]="tick()" />
      </div>
      <div class="mb-3">
        <label class="form-label required" for="password">Password</label>
        <input id="password" type="password" class="form-control" formControlName="password" autocomplete="new-password" />
        <div class="form-text">{{ hint }}</div>
        <app-field-error [control]="form.controls.password" label="Password" [server]="serverErrors()['password']" [tick]="tick()" />
      </div>
      <div class="mb-3">
        <label class="form-label required" for="passwordConfirmation">Confirm password</label>
        <input id="passwordConfirmation" type="password" class="form-control" formControlName="passwordConfirmation" autocomplete="new-password" />
        <app-field-error [control]="form.controls.passwordConfirmation" label="Confirmation" [server]="serverErrors()['passwordConfirmation']" [tick]="tick()" />
      </div>
      <button type="submit" class="btn btn-primary w-100" [disabled]="busy()">
        @if (busy()) {
          <span class="spinner-border spinner-border-sm me-1"></span>
        }
        Register
      </button>
    </form>
    <p class="text-center small mt-3 mb-0">Already registered? <a routerLink="/login">Sign in</a></p>
  `,
})
export class RegisterComponent {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly hint = PASSWORD_HINT;
  protected readonly form = this.fb.group(
    {
      name: ['', [Validators.required, Validators.maxLength(150)]],
      email: ['', [Validators.required, Validators.email]],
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
    this.serverErrors.set({});
    this.auth.register(this.form.getRawValue()).subscribe({
      next: (user) => {
        this.busy.set(false);
        this.router.navigate([user.emailVerified ? '/dashboard' : '/verify-notice']);
      },
      error: (err) => {
        this.busy.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.error.set(errorMessage(err, 'Registration failed.'));
      },
    });
  }
}
