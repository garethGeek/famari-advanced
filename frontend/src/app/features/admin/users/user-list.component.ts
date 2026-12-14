import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { PagedList } from '../../../shared/utils/paged-list';
import { PASSWORD_HINT, PASSWORD_PATTERN, matchFields } from '../../auth/password.validators';
import { RoleDto, UserDto, UserRequest } from '../models/admin.models';
import { RoleService } from '../services/role.service';
import { UserAdminService } from '../services/user-admin.service';

@Component({
  selector: 'app-user-list',
  imports: [
    DatePipe,
    ReactiveFormsModule,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    ModalComponent,
    FieldErrorComponent,
  ],
  templateUrl: './user-list.component.html',
})
export class UserListComponent implements OnInit {
  private readonly users = inject(UserAdminService);
  private readonly roleService = inject(RoleService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly fb = inject(NonNullableFormBuilder);
  protected readonly auth = inject(AuthService);

  protected readonly list = new PagedList<UserDto>((q) => this.users.list(q), { sortBy: 'name', direction: 'asc' });
  protected readonly roles = signal<RoleDto[]>([]);
  protected readonly hint = PASSWORD_HINT;

  protected readonly formOpen = signal(false);
  protected readonly editing = signal<UserDto | null>(null);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group(
    {
      name: ['', [Validators.required, Validators.maxLength(150)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.pattern(PASSWORD_PATTERN)],
      passwordConfirmation: [''],
      roleIds: this.fb.control<number[]>([]),
    },
    { validators: matchFields('password', 'passwordConfirmation') },
  );

  ngOnInit(): void {
    this.list.load();
    this.roleService.roles().subscribe({ next: (r) => this.roles.set(r), error: (e) => this.notify.httpError(e) });
  }

  protected openCreate(): void {
    this.editing.set(null);
    this.form.reset({ name: '', email: '', password: '', passwordConfirmation: '', roleIds: [] });
    this.form.controls.password.setValidators([Validators.required, Validators.pattern(PASSWORD_PATTERN)]);
    this.form.controls.password.updateValueAndValidity();
    this.serverErrors.set({});
    this.formOpen.set(true);
  }

  protected openEdit(user: UserDto): void {
    this.editing.set(user);
    this.form.reset({
      name: user.name,
      email: user.email,
      password: '',
      passwordConfirmation: '',
      roleIds: user.roles.map((r) => r.id),
    });
    this.form.controls.password.setValidators([Validators.pattern(PASSWORD_PATTERN)]);
    this.form.controls.password.updateValueAndValidity();
    this.serverErrors.set({});
    this.formOpen.set(true);
  }

  protected toggleRole(id: number, checked: boolean): void {
    const ids = this.form.controls.roleIds.value;
    this.form.controls.roleIds.setValue(checked ? [...ids, id] : ids.filter((x) => x !== id));
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: UserRequest = { name: v.name, email: v.email, roleIds: v.roleIds };
    if (v.password) {
      body.password = v.password;
      body.passwordConfirmation = v.passwordConfirmation;
    }
    const editing = this.editing();
    this.saving.set(true);
    this.serverErrors.set({});
    const request = editing ? this.users.update(editing.id, body) : this.users.create(body);
    request.subscribe({
      next: (r) => {
        this.saving.set(false);
        this.formOpen.set(false);
        this.notify.success(r.description);
        this.list.load();
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  protected async toggleEnabled(user: UserDto): Promise<void> {
    const action = user.enabled ? 'disable' : 'enable';
    const ok = await this.confirm.ask({
      message: `${user.enabled ? 'Disable' : 'Enable'} ${user.name}?${user.enabled ? ' They will be signed out and cannot sign in.' : ''}`,
      variant: user.enabled ? 'warning' : 'success',
      confirmText: user.enabled ? 'Disable' : 'Enable',
    });
    if (!ok) {
      return;
    }
    (action === 'disable' ? this.users.disable(user.id) : this.users.enable(user.id)).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  protected unlock(user: UserDto): void {
    this.users.unlock(user.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  protected async remove(user: UserDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete user',
      message: `Delete ${user.name} (${user.email})? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.users.delete(user.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  protected isSelf(user: UserDto): boolean {
    return this.auth.user()?.id === user.id;
  }
}
