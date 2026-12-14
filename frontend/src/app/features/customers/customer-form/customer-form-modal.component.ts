import { Component, effect, inject, input, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ResponseCode } from '../../../core/models/api.models';
import { NotificationService } from '../../../core/services/notification.service';
import { apiError, fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { CUSTOMER_STATUSES, CUSTOMER_TYPES, CustomerDto, CustomerRequest, CustomerStatus, CustomerType } from '../models/customer.models';
import { CustomerService } from '../services/customer.service';

/**
 * Add / edit customer in a modal (PHP customers/create.blade.php and customers/edit.blade.php).
 *   <app-customer-form-modal [open]="formOpen()" [customer]="editing()" (saved)="..." (closed)="formOpen.set(false)" />
 */
@Component({
  selector: 'app-customer-form-modal',
  imports: [ReactiveFormsModule, ModalComponent, FieldErrorComponent, HumanizePipe],
  templateUrl: './customer-form-modal.component.html',
})
export class CustomerFormModalComponent {
  readonly open = input(false);
  /** null = create a new customer. */
  readonly customer = input<CustomerDto | null>(null);
  readonly saved = output<CustomerDto>();
  readonly closed = output<void>();

  private readonly customers = inject(CustomerService);
  private readonly notify = inject(NotificationService);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly types = CUSTOMER_TYPES;
  protected readonly statuses = CUSTOMER_STATUSES;
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(255)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
    phone: ['', [Validators.required, Validators.maxLength(20)]],
    type: this.fb.control<CustomerType | null>(null, Validators.required),
    status: this.fb.control<CustomerStatus>('ACTIVE'),
    address: ['', Validators.maxLength(5000)],
    city: ['', Validators.maxLength(255)],
    postalCode: ['', Validators.maxLength(255)],
    country: ['Tanzania', Validators.maxLength(255)],
    notes: ['', Validators.maxLength(5000)],
  });

  constructor() {
    // Fill the form each time the modal opens
    effect(() => {
      if (!this.open()) {
        return;
      }
      const c = this.customer();
      this.form.reset({
        name: c?.name ?? '',
        email: c?.email ?? '',
        phone: c?.phone ?? '',
        type: c?.type ?? null,
        status: c?.status ?? 'ACTIVE',
        address: c?.address ?? '',
        city: c?.city ?? '',
        postalCode: c?.postalCode ?? '',
        country: c?.country ?? 'Tanzania',
        notes: c?.notes ?? '',
      });
      this.serverErrors.set({});
      this.saving.set(false);
    });
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const editing = this.customer();
    const body: CustomerRequest = {
      name: v.name.trim(),
      email: v.email.trim(),
      phone: v.phone.trim(),
      type: v.type as CustomerType,
      address: v.address.trim() || null,
      city: v.city.trim() || null,
      postalCode: v.postalCode.trim() || null,
      country: v.country.trim() || null,
      notes: v.notes.trim() || null,
      status: editing ? v.status : null,
    };
    this.saving.set(true);
    this.serverErrors.set({});
    const request = editing ? this.customers.update(editing.id, body) : this.customers.create(body);
    request.subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.saved.emit(r.data);
      },
      error: (err) => {
        this.saving.set(false);
        const errors = fieldErrors(err);
        const apiBody = apiError(err);
        if (apiBody?.code === ResponseCode.DUPLICATE) {
          errors['email'] = apiBody.description;
        }
        this.serverErrors.set(errors);
        this.notify.httpError(err);
      },
    });
  }
}
