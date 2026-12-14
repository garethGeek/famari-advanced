import { Component, effect, inject, input, output, signal, untracked } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { MaintenanceRequestDto } from '../models/maintenance-request.models';
import { SparePartDto } from '../models/spare-part.models';
import { MaintenanceRequestService } from '../services/maintenance-request.service';
import { SparePartService } from '../services/spare-part.service';
import { notifyWorkflow } from '../services/workflow-feedback';

/** "Request Spare Parts" modal of PHP workshop/requests/show.blade.php (dynamic part / quantity rows). */
@Component({
  selector: 'app-request-parts-modal',
  imports: [ReactiveFormsModule, ModalComponent, FieldErrorComponent, LoadingComponent, MoneyPipe],
  templateUrl: './request-parts-modal.component.html',
})
export class RequestPartsModalComponent {
  readonly open = input(false);
  readonly requestId = input.required<number>();
  readonly closed = output<void>();
  readonly saved = output<MaintenanceRequestDto>();

  private readonly requests = inject(MaintenanceRequestService);
  private readonly spareParts = inject(SparePartService);
  private readonly notify = inject(NotificationService);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly parts = signal<SparePartDto[]>([]);
  protected readonly loadingParts = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly form = this.fb.group({
    items: this.fb.array([this.line()]),
    justification: ['', Validators.maxLength(2000)],
  });

  constructor() {
    effect(() => {
      if (this.open()) {
        untracked(() => this.reset());
      }
    });
  }

  protected get items() {
    return this.form.controls.items;
  }

  protected addLine(): void {
    if (this.items.length < 50) {
      this.items.push(this.line());
    }
  }

  protected removeLine(index: number): void {
    if (this.items.length > 1) {
      this.items.removeAt(index);
    }
  }

  protected part(id: number | null): SparePartDto | undefined {
    return id === null ? undefined : this.parts().find((p) => p.id === id);
  }

  /** Requested quantity of a part over all rows (duplicates are merged by the API). */
  protected requestedOf(id: number | null): number {
    return this.items.controls
      .filter((c) => c.controls.sparePartId.value === id)
      .reduce((sum, c) => sum + (Number(c.controls.quantity.value) || 0), 0);
  }

  protected estimate(): number {
    return this.items.controls.reduce((sum, c) => {
      const p = this.part(c.controls.sparePartId.value);
      return sum + (p ? p.unitCost * (Number(c.controls.quantity.value) || 0) : 0);
    }, 0);
  }

  protected submit(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.saving.set(true);
    this.serverErrors.set({});
    this.requests
      .requestParts(this.requestId(), {
        items: v.items.map((i) => ({ sparePartId: i.sparePartId!, quantity: i.quantity! })),
        justification: v.justification.trim() || null,
      })
      .subscribe({
        next: (r) => {
          this.saving.set(false);
          notifyWorkflow(this.notify, r.description);
          this.saved.emit(r.data);
        },
        error: (err) => {
          this.saving.set(false);
          this.serverErrors.set(fieldErrors(err));
          this.notify.httpError(err);
        },
      });
  }

  private line() {
    return this.fb.group({
      sparePartId: this.fb.control<number | null>(null, Validators.required),
      quantity: this.fb.control<number | null>(1, [Validators.required, Validators.min(1), Validators.max(100000)]),
    });
  }

  private reset(): void {
    this.items.clear();
    this.items.push(this.line());
    this.form.controls.justification.setValue('');
    this.serverErrors.set({});
    this.loadingParts.set(true);
    this.spareParts.list({ inStock: true, status: 'ACTIVE', size: 500, sortBy: 'name', direction: 'asc' }).subscribe({
      next: (page) => {
        this.parts.set(page.data ?? []);
        this.loadingParts.set(false);
      },
      error: (err) => {
        this.loadingParts.set(false);
        this.notify.httpError(err, 'Could not load the spare parts.');
      },
    });
  }
}
