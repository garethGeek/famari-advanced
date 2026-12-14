import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  FormArray,
  FormControl,
  FormGroup,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import {
  REQUISITION_ITEM_TYPES,
  RequisitionDto,
  RequisitionInventoryOption,
  RequisitionItemDto,
  RequisitionItemRequest,
  RequisitionRequest,
} from './requisition.models';
import { RequisitionService } from './requisition.service';

type ItemMode = 'existing' | 'new';

interface ItemForm {
  mode: FormControl<ItemMode>;
  inventoryItemId: FormControl<number | null>;
  newInventoryName: FormControl<string>;
  itemType: FormControl<string>;
  quantity: FormControl<number>;
  unit: FormControl<string>;
  /** Not editable on this screen (PHP form neither); kept so an update does not drop them. */
  description: FormControl<string>;
  remarks: FormControl<string>;
}

/** PHP: "Please select an inventory item or enter a new inventory item name." */
function itemSourceValidator(group: AbstractControl): ValidationErrors | null {
  const v = group.value as { mode: ItemMode; inventoryItemId: number | null; newInventoryName: string };
  if (v.mode === 'existing' && v.inventoryItemId == null) {
    return { source: true };
  }
  if (v.mode === 'new' && !v.newInventoryName?.trim()) {
    return { source: true };
  }
  return null;
}

/**
 * PHP workshop/requisitions/create and edit (full page with item rows).
 * Routes "requisitions/new" (optional ?jobCardId=) and "requisitions/:id/edit".
 */
@Component({
  selector: 'app-requisition-form',
  imports: [ReactiveFormsModule, RouterLink, HumanizePipe, MoneyPipe, PageHeaderComponent, LoadingComponent, FieldErrorComponent],
  templateUrl: './requisition-form.component.html',
})
export class RequisitionFormComponent implements OnInit {
  /** Route parameter (edit mode). */
  readonly id = input<string>();
  /** Query parameter: create for this job card. */
  readonly jobCardId = input<string>();

  private readonly requisitions = inject(RequisitionService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly isEdit = computed(() => !!this.id());
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly requisition = signal<RequisitionDto | null>(null);
  protected readonly jobCards = signal<Lookup[]>([]);
  protected readonly inventory = signal<RequisitionInventoryOption[]>([]);
  /** Job card fixed by the page (edit, or ?jobCardId=): shown read-only. */
  protected readonly fixedJobCard = signal<{ id: number; label: string } | null>(null);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly itemTypes = REQUISITION_ITEM_TYPES;

  protected readonly form = this.fb.group({
    jobCardId: this.fb.control<number | null>(null, Validators.required),
    description: [''],
    items: this.fb.array<FormGroup<ItemForm>>([]),
  });

  private readonly formValue = toSignal(this.form.valueChanges, { initialValue: this.form.value });
  private readonly inventoryById = computed(() => new Map(this.inventory().map((i) => [i.id, i])));

  /** Estimated total: inventory unit price x quantity (new inventory items start at 0). */
  protected readonly estimatedTotal = computed(() =>
    (this.formValue().items ?? []).reduce((sum, row) => sum + this.rowTotal(row.inventoryItemId ?? null, row.quantity ?? 0, row.mode), 0),
  );

  protected get items(): FormArray<FormGroup<ItemForm>> {
    return this.form.controls.items;
  }

  ngOnInit(): void {
    const id = this.id();
    forkJoin({
      inventory: this.requisitions.inventoryItems(),
      jobCards: id ? of([] as Lookup[]) : this.lookups.jobCards({ openOnly: true }),
      requisition: id ? this.requisitions.get(id) : of(null),
    }).subscribe({
      next: ({ inventory, jobCards, requisition }) => {
        this.inventory.set(inventory);
        this.jobCards.set(jobCards);
        if (requisition) {
          this.initEdit(requisition);
        } else {
          this.initCreate(jobCards);
        }
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the requisition form.');
        this.router.navigate(['/workshop/requisitions']);
      },
    });
  }

  protected addItem(): void {
    this.items.push(this.newItemGroup());
  }

  protected removeItem(index: number): void {
    this.items.removeAt(index);
  }

  protected setMode(index: number, mode: ItemMode): void {
    const row = this.items.at(index);
    row.patchValue({ mode, inventoryItemId: null, newInventoryName: '' });
    if (mode === 'existing') {
      row.patchValue({ itemType: 'other', unit: '' });
    }
  }

  /** PHP form: picking an item fills the hidden type (inventory category) and unit (unit of measure). */
  protected onInventoryChange(index: number): void {
    const row = this.items.at(index);
    const option = this.inventoryById().get(row.controls.inventoryItemId.value ?? -1);
    row.patchValue({
      itemType: this.typeFromCategory(option?.category),
      unit: option?.unitOfMeasure || 'pcs',
    });
  }

  protected unitPrice(index: number): number {
    const row = this.items.at(index).getRawValue();
    return row.mode === 'existing' ? Number(this.inventoryById().get(row.inventoryItemId ?? -1)?.unitPrice ?? 0) : 0;
  }

  protected rowError(index: number, field: string): string | undefined {
    return this.serverErrors()[`items[${index}].${field}`];
  }

  protected showSourceError(index: number): boolean {
    const row = this.items.at(index);
    this.tick();
    return !!row.errors?.['source'] && (row.touched || row.dirty);
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (!this.items.length) {
      this.serverErrors.set({ items: 'Add at least one item' });
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const body: RequisitionRequest = {
      jobCardId: v.jobCardId,
      description: v.description.trim() || null,
      items: v.items.map(
        (row): RequisitionItemRequest => ({
          inventoryItemId: row.mode === 'existing' ? row.inventoryItemId : null,
          newInventoryName: row.mode === 'new' ? row.newInventoryName.trim() : null,
          itemType: row.itemType,
          quantity: Number(row.quantity),
          unit: row.unit.trim() || null,
          description: row.description || null,
          remarks: row.remarks || null,
        }),
      ),
    };
    const editing = this.requisition();
    this.saving.set(true);
    this.serverErrors.set({});
    const request = editing ? this.requisitions.update(editing.id, body) : this.requisitions.create(body);
    request.subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/workshop/requisitions', r.data.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  protected cancelLink(): unknown[] {
    const req = this.requisition();
    if (req) {
      return ['/workshop/requisitions', req.id];
    }
    const fixed = this.fixedJobCard();
    return fixed ? ['/workshop/job-cards', fixed.id] : ['/workshop/requisitions'];
  }

  private initCreate(openJobCards: Lookup[]): void {
    const wanted = this.jobCardId();
    if (wanted) {
      const card = openJobCards.find((c) => String(c.id) === wanted);
      if (!card) {
        this.notify.error('Cannot create requisition for completed or cancelled job card.');
        this.router.navigate(['/workshop/job-cards', wanted]);
        return;
      }
      this.fixedJobCard.set({ id: card.id, label: card.name });
      this.form.controls.jobCardId.setValue(card.id);
    } else if (!openJobCards.length) {
      this.notify.error('No available job cards for requisition creation.');
      this.router.navigate(['/workshop/requisitions']);
      return;
    }
    this.addItem();
  }

  private initEdit(req: RequisitionDto): void {
    if (!req.canEdit) {
      this.notify.error('Cannot edit a requisition that has been submitted.');
      this.router.navigate(['/workshop/requisitions', req.id]);
      return;
    }
    this.requisition.set(req);
    this.fixedJobCard.set({ id: req.jobCardId ?? 0, label: `${req.jobCardNumber} - ${req.jobCardTitle}` });
    this.form.controls.jobCardId.setValue(req.jobCardId);
    this.form.controls.description.setValue(req.description ?? '');
    for (const item of req.items ?? []) {
      this.keepInactiveOption(item);
      this.items.push(this.newItemGroup(item));
    }
    if (!this.items.length) {
      this.addItem();
    }
  }

  /** An item already on the requisition may point to an inventory item that is no longer active. */
  private keepInactiveOption(item: RequisitionItemDto): void {
    if (item.inventoryItemId != null && !this.inventoryById().has(item.inventoryItemId)) {
      this.inventory.update((list) => [
        ...list,
        {
          id: item.inventoryItemId!,
          name: `${item.itemName} (inactive)`,
          sku: null,
          category: item.itemType,
          unitPrice: item.unitPrice,
          unitOfMeasure: item.unit,
          quantityInStock: null,
        },
      ]);
    }
  }

  private newItemGroup(item?: RequisitionItemDto): FormGroup<ItemForm> {
    const linked = item?.inventoryItemId != null;
    return this.fb.group(
      {
        mode: this.fb.control<ItemMode>(item && !linked ? 'new' : 'existing'),
        inventoryItemId: this.fb.control<number | null>(item?.inventoryItemId ?? null),
        newInventoryName: this.fb.control(item && !linked ? item.itemName : '', Validators.maxLength(255)),
        itemType: this.fb.control(item?.itemType ?? 'other', Validators.required),
        quantity: this.fb.control(item?.quantity ?? 1, [Validators.required, Validators.min(1)]),
        unit: this.fb.control(item?.unit ?? '', Validators.maxLength(50)),
        description: this.fb.control(item?.description ?? ''),
        remarks: this.fb.control(item?.remarks ?? ''),
      },
      { validators: itemSourceValidator },
    );
  }

  private rowTotal(inventoryItemId: number | null, quantity: number, mode: ItemMode | undefined): number {
    if (mode !== 'existing' || inventoryItemId == null) {
      return 0;
    }
    return Number(this.inventoryById().get(inventoryItemId)?.unitPrice ?? 0) * Number(quantity || 0);
  }

  private typeFromCategory(category: string | null | undefined): string {
    const value = (category ?? '').trim().toLowerCase();
    return (REQUISITION_ITEM_TYPES as readonly string[]).includes(value) ? value : 'other';
  }
}
