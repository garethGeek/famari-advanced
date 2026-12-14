import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { errorMessage } from '../../../core/utils/error.utils';

/** Opened from the emailed link: /verify-email?token=... */
@Component({
  selector: 'app-verify-email',
  imports: [RouterLink],
  template: `
    <h2 class="h5 mb-3">Email verification</h2>
    @switch (state()) {
      @case ('working') {
        <p class="text-muted"><span class="spinner-border spinner-border-sm me-2"></span>Verifying your email…</p>
      }
      @case ('done') {
        <div class="alert alert-success small">Your email address has been verified.</div>
        <a [routerLink]="auth.isLoggedIn() ? '/dashboard' : '/login'" class="btn btn-primary w-100">Continue</a>
      }
      @case ('failed') {
        <div class="alert alert-danger small">{{ message() }}</div>
        <a [routerLink]="auth.isLoggedIn() ? '/verify-notice' : '/login'" class="btn btn-outline-primary w-100">
          {{ auth.isLoggedIn() ? 'Send a new link' : 'Sign in to request a new link' }}
        </a>
      }
    }
  `,
})
export class VerifyEmailComponent implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly token = inject(ActivatedRoute).snapshot.queryParamMap.get('token') ?? '';

  protected readonly state = signal<'working' | 'done' | 'failed'>('working');
  protected readonly message = signal('');

  ngOnInit(): void {
    if (!this.token) {
      this.state.set('failed');
      this.message.set('This verification link is incomplete.');
      return;
    }
    this.auth.verifyEmail(this.token).subscribe({
      next: () => this.state.set('done'),
      error: (err) => {
        this.state.set('failed');
        this.message.set(errorMessage(err, 'This verification link is invalid or has expired.'));
      },
    });
  }
}
