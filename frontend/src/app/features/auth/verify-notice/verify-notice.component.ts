import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { errorMessage } from '../../../core/utils/error.utils';

/** Shown to signed-in users whose email is not verified yet. */
@Component({
  selector: 'app-verify-notice',
  template: `
    <h2 class="h5 mb-2">Verify your email</h2>
    <p class="text-muted small">
      We sent a verification link to <strong>{{ auth.user()?.email }}</strong>. Open it to activate your account.
    </p>
    @if (message()) {
      <div class="alert small" [class.alert-success]="!failed()" [class.alert-danger]="failed()">{{ message() }}</div>
    }
    <div class="d-grid gap-2">
      <button type="button" class="btn btn-primary" (click)="resend()" [disabled]="busy()">Resend verification email</button>
      <button type="button" class="btn btn-outline-secondary" (click)="check()" [disabled]="busy()">I have verified, continue</button>
      <button type="button" class="btn btn-link text-danger" (click)="auth.logout()">Log out</button>
    </div>
  `,
})
export class VerifyNoticeComponent {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly busy = signal(false);
  protected readonly message = signal('');
  protected readonly failed = signal(false);

  protected resend(): void {
    this.busy.set(true);
    this.auth.resendVerification().subscribe({
      next: (r) => {
        this.busy.set(false);
        this.failed.set(false);
        this.message.set(r.description || 'A new verification link has been sent.');
      },
      error: (err) => {
        this.busy.set(false);
        this.failed.set(true);
        this.message.set(errorMessage(err));
      },
    });
  }

  protected check(): void {
    this.busy.set(true);
    this.auth.reloadUser().subscribe({
      next: (u) => {
        this.busy.set(false);
        if (u.emailVerified) {
          this.router.navigate(['/dashboard']);
        } else {
          this.failed.set(true);
          this.message.set('Your email is not verified yet.');
        }
      },
      error: (err) => {
        this.busy.set(false);
        this.failed.set(true);
        this.message.set(errorMessage(err));
      },
    });
  }
}
