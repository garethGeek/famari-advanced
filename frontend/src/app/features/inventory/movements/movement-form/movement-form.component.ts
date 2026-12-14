import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Lookup } from '../../../../core/models/api.models';
import { ConfirmService } from '../../../../core/services/confirm.service';
import { LookupService } from '../../../../core/services/lookup.service';
import { NotificationService } from '../../../../core/services/notification.service';
import { fieldErrors } from '../../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../../shared/components/field-error/field-error.component';
import { PageHeaderComponent } from '../../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../../shared/components/status-badge/status-badge.component';
import { InventoryItemDto, StockMovementRequest, StockMovementType } from '../../models/inventory.models';
import { InventoryItemService } from '../../services/inventory-item.service';
import { StockMovementService } from '../../services/stock-movement.service';
import { MOVEMENT_TYPES, blankToNull, stockLevelColor, todayIso } from '../../shared/inventory-labels';

/** Whole number; zero is refused for adjustments (signed change) and IN/OUT get min(1) separately. */
function wholeNonZero(control: AbstractControl): ValidationErrors | null {
  const v = control.value;
  if (v === null || v === '') {
    return null;
  }
  const n = Number(v);
  if (!Number.isInteger(n)) {
    return { pattern: true };
  }
  return n === 0 ? { min: { min: 1 } } : null;
}

/** Record a stock movement (PHP inventory/movements/create.blade.php). Query param ?itemId= preselects the item. */
@Component({
  selector: 'app-movement-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, StatusBadgeComponent],
  templateUrl: './movement-form.component.html',
})
export class MovementFormComponent implements OnInit {
  private readonly movements = inject(StockMovementService);
  private readonly itemService = inject(InventoryItemService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  /** Query parameter: item to preselect. */
  readonly itemId = input<string>();

  protected readonly items = signal<Lookup[]>([]);
  protected readonly selectedItem = signal<InventoryItemDto | null>(null);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly types = MOVEMENT_TYPES;
  protected readonly today = todayIso();
  protected readonly levelColor = stockLevelColor;

  protected readonly form = this.fb.group({
    movementDate: [todayIso(), Validators.required],
    inventoryItemId: this.fb.control<number | null>(null, Validators.required),
    type: this.fb.control<StockMovementType | null>(null, Validators.required),
    quantity: this.fb.control<number | null>(null, [Validators.required, Validators.min(1), Validators.pattern(/^\d+$/)]),
    unitCost: this.fb.control<number | null>(null, Validators.min(0)),
    reference: ['', Validators.maxLength(255)],
    notes: ['', Validators.maxLength(2000)],
  });

  private readonly value = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });

  /** Signed change of the stock for the current form values. */
  protected readonly change = computed(() => {
    const v = this.value();
    const qty = Number(v.quantity);
    if (!v.type || v.quantity === null || (v.quantity as unknown) === '' || !Number.isFinite(qty)) {
      return null;
    }
    return v.type === 'OUT' ? -qty : qty;
  });

  protected readonly stockAfter = computed(() => {
    const item = this.selectedItem();
    const change = this.change();
    return item && change !== null ? item.quantityInStock + change : null;
  });

  ngOnInit(): void {
    this.lookups.inventoryItems().subscribe({ next: (i) => this.items.set(i), error: (e) => this.notify.httpError(e) });
    this.form.controls.inventoryItemId.valueChanges.subscribe((id) => this.loadItem(id));
    this.form.controls.type.valueChanges.subscribe((type) => this.applyQuantityRules(type));
    const preselect = Number(this.itemId());
    if (preselect) {
      this.form.controls.inventoryItemId.setValue(preselect);
    }
  }

  protected async save(): Promise<void> {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const after = this.stockAfter();
    const item = this.selectedItem();
    if (after !== null && after < 0) {
      this.notify.error(`Insufficient stock: only ${item?.quantityInStock ?? 0} ${item?.unitOfMeasure ?? ''} available.`);
      return;
    }
    const v = this.form.getRawValue();
    if (v.type === 'ADJUSTMENT' && item) {
      const change = Number(v.quantity);
      const ok = await this.confirm.ask({
        title: 'Stock adjustment',
        message: `Adjust the stock of ${item.name} by ${change > 0 ? '+' : ''}${change} (from ${item.quantityInStock} to ${item.quantityInStock + change})?`,
        variant: 'warning',
        confirmText: 'Record adjustment',
      });
      if (!ok) {
        return;
      }
    }
    const body: StockMovementRequest = {
      inventoryItemId: Number(v.inventoryItemId),
      type: v.type!,
      quantity: Number(v.quantity),
      movementDate: v.movementDate,
      reference: blankToNull(v.reference),
      notes: blankToNull(v.notes),
      unitCost: v.unitCost === null || (v.unitCost as unknown) === '' ? null : Number(v.unitCost),
    };
    this.saving.set(true);
    this.serverErrors.set({});
    this.movements.create(body).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        if (r.data.lowStock) {
          this.notify.warning(`${r.data.itemName} is at or below its minimum stock level (${r.data.currentStock} left, minimum ${r.data.minimumStockLevel}).`);
        }
        this.router.navigate(['/inventory/movements']);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
        // The stock may have changed meanwhile: show the current figure
        this.loadItem(this.form.controls.inventoryItemId.value);
      },
    });
  }

  private loadItem(id: number | null): void {
    this.selectedItem.set(null);
    if (!id) {
      return;
    }
    this.itemService.get(id).subscribe({
      next: (item) => {
        if (this.form.controls.inventoryItemId.value === id) {
          this.selectedItem.set(item);
        }
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  /** IN/OUT take a positive quantity; an adjustment takes a signed, non-zero change. */
  private applyQuantityRules(type: StockMovementType | null): void {
    const quantity = this.form.controls.quantity;
    quantity.setValidators(
      type === 'ADJUSTMENT' ? [Validators.required, wholeNonZero] : [Validators.required, Validators.min(1), Validators.pattern(/^\d+$/)],
    );
    quantity.updateValueAndValidity();
  }
}
