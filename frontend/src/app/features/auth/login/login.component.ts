import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { errorMessage, fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink, FieldErrorComponent],
  template: `
    <h2 class="h5 mb-3">Sign in</h2>
    @if (error()) {
      <div class="alert alert-danger py-2 small">{{ error() }}</div>
    }
    <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
      <div class="mb-3">
        <label class="form-label" for="email">Email</label>
        <input id="email" type="email" class="form-control" formControlName="email" autocomplete="username" />
        <app-field-error [control]="form.controls.email" label="Email" [server]="serverErrors()['email']" [tick]="tick()" />
      </div>
      <div class="mb-3">
        <label class="form-label" for="password">Password</label>
        <div class="input-group">
          <input id="password" [type]="showPassword() ? 'text' : 'password'" class="form-control" formControlName="password" autocomplete="current-password" />
          <button class="btn btn-outline-secondary" type="button" (click)="showPassword.set(!showPassword())" [attr.aria-label]="showPassword() ? 'Hide password' : 'Show password'">
            <i class="bi" [class]="showPassword() ? 'bi bi-eye-slash' : 'bi bi-eye'"></i>
          </button>
        </div>
        <app-field-error [control]="form.controls.password" label="Password" [server]="serverErrors()['password']" [tick]="tick()" />
      </div>
      <div class="d-flex justify-content-end mb-3">
        <a routerLink="/forgot-password" class="small">Forgot your password?</a>
      </div>
      <button type="submit" class="btn btn-primary w-100" [disabled]="busy()">
        @if (busy()) {
          <span class="spinner-border spinner-border-sm me-1"></span>
        }
        Sign in
      </button>
    </form>
    <p class="text-center small mt-3 mb-0">No account? <a routerLink="/register">Register</a></p>
  `,
})
export class LoginComponent {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly form = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly showPassword = signal(false);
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
    this.auth.login(this.form.getRawValue()).subscribe({
      next: (user) => {
        this.busy.set(false);
        if (!user.emailVerified) {
          this.router.navigate(['/verify-notice']);
          return;
        }
        const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
        this.router.navigateByUrl(returnUrl && returnUrl.startsWith('/') ? returnUrl : '/dashboard');
      },
      error: (err) => {
        this.busy.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.error.set(errorMessage(err, 'Sign in failed.'));
      },
    });
  }
}
