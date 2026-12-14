import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PART_CATEGORIES, PART_STATUSES, PART_UNITS } from '../models/maintenance-options';
import { SparePartRequest, SparePartStatus } from '../models/spare-part.models';
import { SparePartService } from '../services/spare-part.service';

/**
 * PHP workshop/parts/create.blade.php, also used for editing (the PHP list linked an edit modal that
 * did not exist). On edit the stock is read-only: it changes through "Update Stock".
 */
@Component({
  selector: 'app-spare-part-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent],
  templateUrl: './spare-part-form.component.html',
})
export class SparePartFormComponent implements OnInit {
  /** Route parameter :id (edit only). */
  readonly id = input<string>();

  private readonly spareParts = inject(SparePartService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly editing = computed(() => !!this.id());
  protected readonly categories = PART_CATEGORIES;
  protected readonly units = PART_UNITS;
  protected readonly statuses = PART_STATUSES;
  protected readonly requiredValidator = Validators.required;
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  /** Stops the automatic part number once the user types one. */
  private partNumberTyped = false;

  protected readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(255)]],
    partNumber: ['', [Validators.required, Validators.maxLength(255)]],
    category: ['', [Validators.required, Validators.maxLength(255)]],
    supplier: ['', Validators.maxLength(255)],
    brand: ['', Validators.maxLength(255)],
    unitCost: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
    stockQuantity: this.fb.control<number | null>(0, [Validators.required, Validators.min(0)]),
    minimumStock: this.fb.control<number | null>(5, [Validators.required, Validators.min(1)]),
    unit: ['', [Validators.required, Validators.maxLength(50)]],
    location: ['', Validators.maxLength(255)],
    warrantyPeriod: this.fb.control<number | null>(null, Validators.min(0)),
    status: this.fb.control<SparePartStatus>('ACTIVE'),
    description: ['', Validators.maxLength(10000)],
    modelCompatibility: ['', Validators.maxLength(255)],
    isCritical: [false],
  });

  private readonly stockValues = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });

  /** PHP warned (toastr) when the minimum is above a non-zero opening stock. */
  protected readonly minimumAboveStock = computed(() => {
    const v = this.stockValues();
    const stock = Number(v.stockQuantity);
    return !this.editing() && stock > 0 && Number(v.minimumStock) > stock;
  });

  ngOnInit(): void {
    const id = this.id();
    if (!id) {
      return;
    }
    this.form.controls.stockQuantity.disable();
    this.loading.set(true);
    this.spareParts.get(id).subscribe({
      next: (p) => {
        this.partNumberTyped = true;
        this.form.reset({
          name: p.name,
          partNumber: p.partNumber,
          category: p.category,
          supplier: p.supplier ?? '',
          brand: p.brand ?? '',
          unitCost: p.unitCost,
          stockQuantity: p.stockQuantity,
          minimumStock: p.minimumStock,
          unit: p.unit ?? '',
          location: p.location ?? '',
          warrantyPeriod: p.warrantyPeriod,
          status: p.status,
          description: p.description ?? '',
          modelCompatibility: p.modelCompatibility ?? '',
          isCritical: p.critical,
        });
        if (!p.unit) {
          this.form.controls.unit.removeValidators(Validators.required);
          this.form.controls.unit.updateValueAndValidity();
        }
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the spare part.');
      },
    });
  }

  protected partNumberInput(): void {
    this.partNumberTyped = this.form.controls.partNumber.value.trim() !== '';
  }

  /** CAT-NAME-#### from the category and name (PHP page script). */
  protected suggestPartNumber(): void {
    if (this.editing() || this.partNumberTyped) {
      return;
    }
    const { category, name } = this.form.getRawValue();
    if (category && name) {
      const categoryCode = category.substring(0, 3).toUpperCase();
      const nameCode = name.replace(/[^a-zA-Z0-9]/g, '').substring(0, 6).toUpperCase();
      const suffix = Date.now().toString().slice(-4);
      this.form.controls.partNumber.setValue(`${categoryCode}-${nameCode}-${suffix}`);
    }
  }

  /** Suggested minimum stock from the unit cost while the minimum is still at most 5 (PHP page script). */
  protected suggestMinimumStock(): void {
    const { unitCost, minimumStock } = this.form.getRawValue();
    const cost = Number(unitCost);
    if (cost && Number(minimumStock) <= 5) {
      this.form.controls.minimumStock.setValue(cost < 10 ? 10 : cost < 50 ? 5 : 2);
    }
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: SparePartRequest = {
      partNumber: v.partNumber.trim(),
      name: v.name.trim(),
      description: v.description.trim() || null,
      category: v.category,
      supplier: v.supplier.trim() || null,
      brand: v.brand.trim() || null,
      modelCompatibility: v.modelCompatibility.trim() || null,
      unitCost: v.unitCost!,
      stockQuantity: this.editing() ? null : v.stockQuantity,
      minimumStock: v.minimumStock!,
      location: v.location.trim() || null,
      unit: v.unit || null,
      warrantyPeriod: v.warrantyPeriod,
      isCritical: v.isCritical,
      status: v.status,
    };
    const id = this.id();
    this.saving.set(true);
    this.serverErrors.set({});
    (id ? this.spareParts.update(id, body) : this.spareParts.create(body)).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/workshop/spare-parts']);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }
}
