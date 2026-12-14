import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Lookup } from '../../../../core/models/api.models';
import { ConfirmService } from '../../../../core/services/confirm.service';
import { LookupService } from '../../../../core/services/lookup.service';
import { NotificationService } from '../../../../core/services/notification.service';
import { fieldErrors } from '../../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../../shared/components/page-header/page-header.component';
import { InventoryItemDto, InventoryItemRequest, InventoryItemStatus } from '../../models/inventory.models';
import { InventoryItemService } from '../../services/inventory-item.service';
import { ITEM_STATUSES, blankToNull } from '../../shared/inventory-labels';

/** Maximum stock level, when given, may not be lower than the minimum. */
function maxNotBelowMin(group: AbstractControl): ValidationErrors | null {
  const min = group.get('minimumStockLevel')?.value;
  const max = group.get('maximumStockLevel')?.value;
  return max !== null && max !== '' && min !== null && min !== '' && Number(max) < Number(min) ? { maxBelowMin: true } : null;
}

/** Create / edit an item (PHP inventory/items/create.blade.php and edit.blade.php). Route param :id = edit. */
@Component({
  selector: 'app-item-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent],
  templateUrl: './item-form.component.html',
})
export class ItemFormComponent implements OnInit {
  private readonly items = inject(InventoryItemService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  /** Route parameter (component input binding); absent when creating. */
  readonly id = input<string>();

  protected readonly editing = computed(() => !!this.id());
  protected readonly item = signal<InventoryItemDto | null>(null);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly suppliers = signal<Lookup[]>([]);
  protected readonly categories = signal<string[]>([]);
  protected readonly statuses = ITEM_STATUSES;

  protected readonly form = this.fb.group(
    {
      sku: ['', [Validators.required, Validators.maxLength(100)]],
      name: ['', [Validators.required, Validators.maxLength(255)]],
      category: ['', Validators.maxLength(100)],
      unitPrice: this.fb.control<number | null>(null, [Validators.min(0)]),
      quantityInStock: this.fb.control<number | null>(0, [Validators.required, Validators.min(0), Validators.pattern(/^\d+$/)]),
      minimumStockLevel: this.fb.control<number | null>(0, [Validators.required, Validators.min(0), Validators.pattern(/^\d+$/)]),
      maximumStockLevel: this.fb.control<number | null>(null, [Validators.min(1), Validators.pattern(/^\d+$/)]),
      unitOfMeasure: ['', Validators.maxLength(50)],
      location: ['', Validators.maxLength(255)],
      status: this.fb.control<InventoryItemStatus>('ACTIVE', Validators.required),
      supplierId: this.fb.control<number | null>(null),
      description: ['', Validators.maxLength(5000)],
    },
    { validators: maxNotBelowMin },
  );

  ngOnInit(): void {
    this.lookups.suppliers().subscribe({ next: (s) => this.suppliers.set(s), error: (e) => this.notify.httpError(e) });
    this.items.categories().subscribe({ next: (c) => this.categories.set(c), error: (e) => this.notify.httpError(e) });
    const id = this.id();
    if (id) {
      this.loading.set(true);
      this.items.get(id).subscribe({
        next: (item) => {
          this.item.set(item);
          this.form.reset({
            sku: item.sku,
            name: item.name,
            category: item.category ?? '',
            unitPrice: item.unitPrice,
            quantityInStock: item.quantityInStock,
            minimumStockLevel: item.minimumStockLevel,
            maximumStockLevel: item.maximumStockLevel,
            unitOfMeasure: item.unitOfMeasure ?? '',
            location: item.location ?? '',
            status: item.status ?? 'ACTIVE',
            supplierId: item.supplierId,
            description: item.description ?? '',
          });
          this.loading.set(false);
        },
        error: (err) => {
          this.loading.set(false);
          this.notify.httpError(err, 'Could not load the item.');
          this.router.navigate(['/inventory/items']);
        },
      });
    }
  }

  /** The supplier stays selectable even when it is no longer active. */
  protected readonly supplierOptions = computed(() => {
    const current = this.item();
    const list = this.suppliers();
    if (current?.supplierId && !list.some((s) => s.id === current.supplierId)) {
      return [{ id: current.supplierId, name: `${current.supplierName ?? 'Supplier #' + current.supplierId} (inactive)` }, ...list];
    }
    return list;
  });

  protected async save(): Promise<void> {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: InventoryItemRequest = {
      sku: v.sku.trim(),
      name: v.name.trim(),
      category: blankToNull(v.category),
      unitPrice: v.unitPrice === null || (v.unitPrice as unknown) === '' ? null : Number(v.unitPrice),
      quantityInStock: Number(v.quantityInStock ?? 0),
      minimumStockLevel: Number(v.minimumStockLevel ?? 0),
      maximumStockLevel: v.maximumStockLevel === null || (v.maximumStockLevel as unknown) === '' ? null : Number(v.maximumStockLevel),
      unitOfMeasure: blankToNull(v.unitOfMeasure),
      location: blankToNull(v.location),
      status: v.status,
      supplierId: v.supplierId ? Number(v.supplierId) : null,
      description: blankToNull(v.description),
    };

    const existing = this.item();
    if (existing && body.quantityInStock !== existing.quantityInStock) {
      const change = body.quantityInStock - existing.quantityInStock;
      const ok = await this.confirm.ask({
        title: 'Stock adjustment',
        message: `The quantity changes from ${existing.quantityInStock} to ${body.quantityInStock}. This records a stock adjustment of ${change > 0 ? '+' : ''}${change}. Continue?`,
        variant: 'warning',
        confirmText: 'Save and adjust',
      });
      if (!ok) {
        return;
      }
    }

    this.saving.set(true);
    this.serverErrors.set({});
    const request = existing ? this.items.update(existing.id, body) : this.items.create(body);
    request.subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/inventory/items', r.data.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }
}
