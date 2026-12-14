import { Component, computed, effect, inject, input, output, signal, untracked } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { STOCK_REASONS } from '../models/maintenance-options';
import { SparePartDto } from '../models/spare-part.models';
import { SparePartService } from '../services/spare-part.service';

/** "Update Stock" modal of PHP workshop/parts/index.blade.php (positive adds, negative subtracts). */
@Component({
  selector: 'app-stock-adjust-modal',
  imports: [ReactiveFormsModule, ModalComponent, FieldErrorComponent],
  template: `
    <app-modal [open]="!!part()" [title]="'Update Stock - ' + (part()?.name ?? '')" (closed)="closed.emit()">
      @if (part(); as p) {
        <form [formGroup]="form" (ngSubmit)="submit()" id="stock-adjust-form" novalidate>
          <p class="text-muted small">
            Current stock: <strong>{{ p.stockQuantity }}</strong> {{ p.unit || '' }} · Minimum: {{ p.minimumStock }}
          </p>
          <div class="mb-3">
            <label class="form-label required" for="sa-change">Stock Change</label>
            <input id="sa-change" type="number" step="1" class="form-control" formControlName="stockChange" placeholder="Enter positive number to add, negative to subtract" />
            <app-field-error [control]="form.controls.stockChange" label="Stock change" [server]="serverErrors()['stockChange']" [tick]="tick()" />
            @if (newStock() !== null) {
              <div class="form-text" [class.text-danger]="newStock()! < 0">New stock: {{ newStock() }}</div>
            }
          </div>
          <div class="mb-3">
            <label class="form-label required" for="sa-reason">Reason</label>
            <select id="sa-reason" class="form-select" formControlName="reason">
              <option value="">Select reason</option>
              @for (r of reasons; track r.value) {
                <option [value]="r.value">{{ r.label }}</option>
              }
            </select>
            <app-field-error [control]="form.controls.reason" label="Reason" [server]="serverErrors()['reason']" [tick]="tick()" />
          </div>
          <div>
            <label class="form-label" for="sa-notes">Notes (Optional)</label>
            <textarea id="sa-notes" rows="2" class="form-control" formControlName="notes"></textarea>
            <app-field-error [control]="form.controls.notes" label="Notes" [server]="serverErrors()['notes']" [tick]="tick()" />
          </div>
        </form>
      }
      <ng-container footer>
        <button type="button" class="btn btn-light" (click)="closed.emit()">Cancel</button>
        <button type="submit" form="stock-adjust-form" class="btn btn-primary" [disabled]="saving()">
          @if (saving()) {
            <span class="spinner-border spinner-border-sm me-1"></span>
          }
          Update Stock
        </button>
      </ng-container>
    </app-modal>
  `,
})
export class StockAdjustModalComponent {
  /** The part to adjust; null keeps the modal closed. */
  readonly part = input<SparePartDto | null>(null);
  readonly closed = output<void>();
  readonly saved = output<SparePartDto>();

  private readonly spareParts = inject(SparePartService);
  private readonly notify = inject(NotificationService);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly reasons = STOCK_REASONS;
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group({
    stockChange: this.fb.control<number | null>(null, [Validators.required, Validators.min(-1000000), Validators.max(1000000)]),
    reason: ['', Validators.required],
    notes: ['', Validators.maxLength(2000)],
  });

  private readonly change = toSignal(this.form.controls.stockChange.valueChanges, { initialValue: null });

  protected readonly newStock = computed(() => {
    const p = this.part();
    const c = Number(this.change());
    return p && c ? p.stockQuantity + c : null;
  });

  constructor() {
    effect(() => {
      if (this.part()) {
        untracked(() => {
          this.form.reset({ stockChange: null, reason: '', notes: '' });
          this.serverErrors.set({});
          this.tick.set(0);
        });
      }
    });
  }

  protected submit(): void {
    const p = this.part();
    this.tick.update((n) => n + 1);
    const v = this.form.getRawValue();
    if (v.stockChange === 0) {
      this.serverErrors.set({ stockChange: 'The stock change may not be zero.' });
      return;
    }
    if (!p || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    if (p.stockQuantity + v.stockChange! < 0) {
      this.serverErrors.set({ stockChange: `Only ${p.stockQuantity} in stock: the stock cannot go below zero.` });
      return;
    }
    this.saving.set(true);
    this.serverErrors.set({});
    this.spareParts
      .adjustStock(p.id, { stockChange: v.stockChange!, reason: v.reason, notes: v.notes.trim() || null })
      .subscribe({
        next: (r) => {
          this.saving.set(false);
          this.notify.success(r.description);
          this.saved.emit(r.data);
        },
        error: (err) => {
          this.saving.set(false);
          this.serverErrors.set(fieldErrors(err));
          this.notify.httpError(err);
        },
      });
  }
}
