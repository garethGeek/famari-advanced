import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import {
  ACCOUNT_SUBTYPES, ACCOUNT_TYPES, ACCOUNT_TYPE_COLORS, AccountSubtype, AccountType, ChartOfAccount, ChartOfAccountSummary,
  optionLabel,
} from '../models/accounting.models';
import { ChartOfAccountService } from '../services/chart-of-account.service';

/**
 * PHP views accounting/chart-of-accounts/index (5 balance cards, table) and chart-of-accounts/create
 * (shown here as a modal, also used to edit). Route: /accounting/chart-of-accounts
 */
@Component({
  selector: 'app-chart-of-accounts',
  imports: [
    ReactiveFormsModule, MoneyPipe, PageHeaderComponent, StatCardComponent, PaginationComponent, LoadingComponent,
    EmptyStateComponent, ModalComponent, FieldErrorComponent,
  ],
  templateUrl: './chart-of-accounts.component.html',
})
export class ChartOfAccountsComponent implements OnInit {
  private readonly accounts = inject(ChartOfAccountService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly list = new PagedList<ChartOfAccount>((q) => this.accounts.list(q), { sortBy: 'accountCode', direction: 'asc', size: 50 });
  protected readonly summary = signal<ChartOfAccountSummary | null>(null);
  protected readonly parents = signal<Lookup[]>([]);
  protected readonly types = ACCOUNT_TYPES;
  protected readonly typeColors = ACCOUNT_TYPE_COLORS;

  protected readonly modalOpen = signal(false);
  protected readonly editing = signal<ChartOfAccount | null>(null);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group({
    accountCode: ['', [Validators.required, Validators.maxLength(20)]],
    accountName: ['', [Validators.required, Validators.maxLength(255)]],
    accountType: this.fb.control<AccountType | ''>('', Validators.required),
    accountSubtype: this.fb.control<AccountSubtype | ''>(''),
    parentAccountId: this.fb.control<number | null>(null),
    openingBalance: this.fb.control<number | null>(0),
    description: ['', Validators.maxLength(2000)],
    isActive: [true],
  });

  private readonly selectedType = toSignal(this.form.controls.accountType.valueChanges, { initialValue: '' as AccountType | '' });
  protected readonly subtypes = computed(() => {
    const type = this.selectedType();
    return type ? ACCOUNT_SUBTYPES[type] : [];
  });
  /** Parents are loaded for the selected type (API rule: same type); the account itself is never offered. */
  protected readonly parentOptions = computed(() => {
    const self = this.editing()?.id;
    return this.parents().filter((p) => p.id !== self);
  });

  ngOnInit(): void {
    this.list.load();
    this.loadSummary();
  }

  protected typeLabel(type: AccountType): string {
    return optionLabel(this.types, type);
  }

  protected subtypeLabel(account: ChartOfAccount): string {
    return account.accountSubtype ? optionLabel(ACCOUNT_SUBTYPES[account.accountType], account.accountSubtype) : '';
  }

  protected openCreate(): void {
    this.editing.set(null);
    this.form.reset({ accountCode: '', accountName: '', accountType: '', accountSubtype: '', parentAccountId: null, openingBalance: 0, description: '', isActive: true });
    this.form.controls.accountCode.enable();
    this.form.controls.accountType.enable();
    this.openModal();
  }

  protected openEdit(account: ChartOfAccount): void {
    this.editing.set(account);
    this.form.reset({
      accountCode: account.accountCode,
      accountName: account.accountName,
      accountType: account.accountType,
      accountSubtype: account.accountSubtype ?? '',
      parentAccountId: account.parentAccountId,
      openingBalance: account.openingBalance,
      description: account.description ?? '',
      isActive: account.isActive,
    });
    if (account.isSystemAccount) {
      this.form.controls.accountCode.disable();
      this.form.controls.accountType.disable();
    } else {
      this.form.controls.accountCode.enable();
      this.form.controls.accountType.enable();
    }
    this.openModal();
  }

  protected onTypeChange(): void {
    const subtype = this.form.controls.accountSubtype.value;
    if (subtype && !this.subtypes().some((s) => s.value === subtype)) {
      this.form.controls.accountSubtype.setValue('');
    }
    this.form.controls.parentAccountId.setValue(null);
    this.loadParents(this.form.controls.accountType.value);
  }

  protected closeModal(): void {
    this.modalOpen.set(false);
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body = {
      accountCode: v.accountCode.trim(),
      accountName: v.accountName.trim(),
      accountType: v.accountType as AccountType,
      accountSubtype: (v.accountSubtype || null) as AccountSubtype | null,
      parentAccountId: v.parentAccountId ? Number(v.parentAccountId) : null,
      description: v.description.trim() || null,
      openingBalance: v.openingBalance ?? 0,
      isActive: v.isActive,
    };
    const current = this.editing();
    const request = current ? this.accounts.update(current.id, body) : this.accounts.create(body);
    this.saving.set(true);
    this.serverErrors.set({});
    request.subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.modalOpen.set(false);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  protected async remove(account: ChartOfAccount): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Confirm Delete',
      message: `Are you sure you want to delete account ${account.accountCode} - ${account.accountName}?`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.accounts.delete(account.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private openModal(): void {
    this.serverErrors.set({});
    this.tick.set(0);
    this.modalOpen.set(true);
    this.loadParents(this.form.controls.accountType.value);
  }

  private loadParents(type: AccountType | ''): void {
    if (!type) {
      this.parents.set([]);
      return;
    }
    this.lookups.accounts({ accountType: type, activeOnly: true }).subscribe({
      next: (a) => this.parents.set(a),
      error: (e) => this.notify.httpError(e),
    });
  }

  private loadSummary(): void {
    this.accounts.summary().subscribe({ next: (s) => this.summary.set(s), error: (e) => this.notify.httpError(e) });
  }
}
