import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { NotificationService } from '../../../../core/services/notification.service';
import { fieldErrors } from '../../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../../shared/components/page-header/page-header.component';
import { SupplierDto, SupplierRequest, SupplierStatus } from '../../models/inventory.models';
import { SupplierService } from '../../services/supplier.service';
import { SUPPLIER_STATUSES, blankToNull } from '../../shared/inventory-labels';

/** Create / edit a supplier (PHP inventory/suppliers/create.blade.php and edit.blade.php). Route param :id = edit. */
@Component({
  selector: 'app-supplier-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent],
  templateUrl: './supplier-form.component.html',
})
export class SupplierFormComponent implements OnInit {
  private readonly suppliers = inject(SupplierService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly id = input<string>();

  protected readonly editing = computed(() => !!this.id());
  protected readonly supplier = signal<SupplierDto | null>(null);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly statuses = SUPPLIER_STATUSES;

  protected readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(255)]],
    contactPerson: ['', Validators.maxLength(255)],
    phone: ['', Validators.maxLength(50)],
    email: ['', [Validators.email, Validators.maxLength(255)]],
    address: ['', Validators.maxLength(2000)],
    taxNumber: ['', Validators.maxLength(100)],
    status: this.fb.control<SupplierStatus>('ACTIVE', Validators.required),
  });

  ngOnInit(): void {
    const id = this.id();
    if (!id) {
      return;
    }
    this.loading.set(true);
    this.suppliers.get(id).subscribe({
      next: (s) => {
        this.supplier.set(s);
        this.form.reset({
          name: s.name,
          contactPerson: s.contactPerson ?? '',
          phone: s.phone ?? '',
          email: s.email ?? '',
          address: s.address ?? '',
          taxNumber: s.taxNumber ?? '',
          status: s.status,
        });
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the supplier.');
        this.router.navigate(['/inventory/suppliers']);
      },
    });
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: SupplierRequest = {
      name: v.name.trim(),
      contactPerson: blankToNull(v.contactPerson),
      phone: blankToNull(v.phone),
      email: blankToNull(v.email),
      address: blankToNull(v.address),
      taxNumber: blankToNull(v.taxNumber),
      status: v.status,
    };
    const existing = this.supplier();
    this.saving.set(true);
    this.serverErrors.set({});
    (existing ? this.suppliers.update(existing.id, body) : this.suppliers.create(body)).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/inventory/suppliers', r.data.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }
}
