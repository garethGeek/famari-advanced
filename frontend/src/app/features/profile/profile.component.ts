import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { DatePipe } from '@angular/common';
import { AuthService } from '../../core/auth/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { ConfirmService } from '../../core/services/confirm.service';
import { fieldErrors } from '../../core/utils/error.utils';
import { FieldErrorComponent } from '../../shared/components/field-error/field-error.component';
import { PageHeaderComponent } from '../../shared/components/page-header/page-header.component';
import { PASSWORD_HINT, matchFields, passwordValidators } from '../auth/password.validators';

@Component({
  selector: 'app-profile',
  imports: [ReactiveFormsModule, DatePipe, FieldErrorComponent, PageHeaderComponent],
  templateUrl: './profile.component.html',
})
export class ProfileComponent {
  protected readonly auth = inject(AuthService);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  protected readonly hint = PASSWORD_HINT;
  protected readonly mustChange = inject(ActivatedRoute).snapshot.queryParamMap.has('changePassword') || !!this.auth.user()?.mustChangePassword;

  protected readonly profileForm = this.fb.group({
    name: [this.auth.user()?.name ?? '', [Validators.required, Validators.maxLength(150)]],
    email: [this.auth.user()?.email ?? '', [Validators.required, Validators.email]],
  });
  protected readonly passwordForm = this.fb.group(
    {
      currentPassword: ['', Validators.required],
      password: ['', passwordValidators],
      passwordConfirmation: ['', Validators.required],
    },
    { validators: matchFields('password', 'passwordConfirmation') },
  );

  protected readonly savingProfile = signal(false);
  protected readonly savingPassword = signal(false);
  protected readonly profileErrors = signal<Record<string, string>>({});
  protected readonly passwordErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected saveProfile(): void {
    this.tick.update((n) => n + 1);
    if (this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }
    this.savingProfile.set(true);
    this.profileErrors.set({});
    this.auth.updateProfile(this.profileForm.getRawValue()).subscribe({
      next: (r) => {
        this.savingProfile.set(false);
        this.notify.success(r.description || 'Profile updated.');
        if (!r.data.emailVerified) {
          this.router.navigate(['/verify-notice']);
        }
      },
      error: (err) => {
        this.savingProfile.set(false);
        this.profileErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  protected changePassword(): void {
    this.tick.update((n) => n + 1);
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }
    this.savingPassword.set(true);
    this.passwordErrors.set({});
    this.auth.changePassword(this.passwordForm.getRawValue()).subscribe({
      next: () => {
        this.savingPassword.set(false);
        this.passwordForm.reset();
        this.notify.success('Password changed.');
        if (this.mustChange) {
          this.router.navigate(['/dashboard']);
        }
      },
      error: (err) => {
        this.savingPassword.set(false);
        this.passwordErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  protected async deleteAccount(): Promise<void> {
    const password = await this.confirm.prompt({
      title: 'Delete account',
      message: 'This permanently deletes your account. Enter your password to confirm.',
      inputLabel: 'Password',
      inputRequired: true,
      confirmText: 'Delete my account',
      variant: 'danger',
    });
    if (password === null) {
      return;
    }
    this.auth.deleteAccount(password).subscribe({
      next: () => {
        this.notify.success('Your account has been deleted.');
        this.router.navigate(['/login']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
