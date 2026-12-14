import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { todayIso } from '../models/maintenance-options';
import { MaintenanceRequestDto, SparePartRequestDto } from '../models/maintenance-request.models';
import { MaintenanceRequestService } from '../services/maintenance-request.service';
import { PartRequestService } from '../services/part-request.service';
import { notifyWorkflow } from '../services/workflow-feedback';
import { PriorityBadgeComponent } from './priority-badge.component';
import { RequestPartsModalComponent } from './request-parts-modal.component';

/**
 * PHP workshop/requests/show.blade.php: request details, assign technician, diagnosis, spare parts
 * (request / approve / reject), complete work, related purchase orders and the activity timeline.
 */
@Component({
  selector: 'app-maintenance-request-detail',
  imports: [
    DatePipe,
    DecimalPipe,
    ReactiveFormsModule,
    RouterLink,
    PageHeaderComponent,
    LoadingComponent,
    FieldErrorComponent,
    StatusBadgeComponent,
    HumanizePipe,
    MoneyPipe,
    PriorityBadgeComponent,
    RequestPartsModalComponent,
  ],
  templateUrl: './maintenance-request-detail.component.html',
})
export class MaintenanceRequestDetailComponent implements OnInit {
  /** Route parameter :id */
  readonly id = input.required<string>();

  private readonly requests = inject(MaintenanceRequestService);
  private readonly partRequests = inject(PartRequestService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly request = signal<MaintenanceRequestDto | null>(null);
  protected readonly loadFailed = signal(false);
  protected readonly technicians = signal<Lookup[]>([]);
  protected readonly busy = signal<string | null>(null);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly partsModalOpen = signal(false);
  protected readonly today = todayIso();

  protected readonly partsTotal = computed(() =>
    (this.request()?.sparePartRequests ?? []).reduce((sum, p) => sum + (p.estimatedCost ?? 0), 0),
  );

  protected readonly assignForm = this.fb.group({
    technicianId: this.fb.control<number | null>(null, Validators.required),
  });

  protected readonly diagnosisForm = this.fb.group({
    diagnosis: ['', [Validators.required, Validators.maxLength(10000)]],
    estimatedCost: this.fb.control<number | null>(null, Validators.min(0)),
    actualHours: this.fb.control<number | null>(null, Validators.min(0)),
  });

  protected readonly completeForm = this.fb.group({
    completionNotes: ['', [Validators.required, Validators.maxLength(10000)]],
    finalCost: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
    completionDate: [todayIso(), Validators.required],
  });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.requests.get(this.id()).subscribe({
      next: (r) => this.show(r),
      error: (err) => {
        this.loadFailed.set(true);
        this.notify.httpError(err, 'Could not load the maintenance request.');
      },
    });
  }

  protected assign(): void {
    const r = this.request();
    this.tick.update((n) => n + 1);
    if (!r || this.assignForm.invalid) {
      this.assignForm.markAllAsTouched();
      return;
    }
    this.run('assign', this.requests.assignTechnician(r.id, this.assignForm.getRawValue().technicianId!));
  }

  protected saveDiagnosis(): void {
    const r = this.request();
    this.tick.update((n) => n + 1);
    if (!r || this.diagnosisForm.invalid) {
      this.diagnosisForm.markAllAsTouched();
      return;
    }
    const v = this.diagnosisForm.getRawValue();
    this.run('diagnosis', this.requests.diagnosis(r.id, { ...v, diagnosis: v.diagnosis.trim() }));
  }

  protected async complete(): Promise<void> {
    const r = this.request();
    this.tick.update((n) => n + 1);
    const v = this.completeForm.getRawValue();
    if (v.completionDate && v.completionDate > this.today) {
      this.serverErrors.set({ completionDate: 'The completion date may not be in the future.' });
      return;
    }
    if (!r || this.completeForm.invalid) {
      this.completeForm.markAllAsTouched();
      return;
    }
    const ok = await this.confirm.ask({
      title: 'Complete work',
      message: `Mark maintenance request #${r.id} as completed? Fleet supervisors will be notified by SMS.`,
      variant: 'success',
      confirmText: 'Mark Complete',
    });
    if (ok) {
      this.run('complete', this.requests.complete(r.id, { ...v, completionNotes: v.completionNotes.trim() }));
    }
  }

  protected async approvePart(part: SparePartRequestDto): Promise<void> {
    const shortage = part.stockQuantity !== null && part.quantityRequested > part.stockQuantity;
    const ok = await this.confirm.ask({
      title: 'Approve spare part',
      message: shortage
        ? `Only ${part.stockQuantity} of ${part.sparePartName} in stock (${part.quantityRequested} requested). A purchase order will be created instead. Continue?`
        : `Approve ${part.quantityRequested} x ${part.sparePartName}? The quantity is taken from stock.`,
      variant: 'success',
      confirmText: 'Approve',
    });
    if (!ok) {
      return;
    }
    this.busy.set('part-' + part.id);
    this.partRequests.approve(part.id).subscribe({
      next: (res) => this.afterPartDecision(res.description),
      error: (err) => this.failPartDecision(err),
    });
  }

  protected async rejectPart(part: SparePartRequestDto): Promise<void> {
    const notes = await this.confirm.prompt({
      title: 'Reject spare part',
      message: `Reject the request for ${part.quantityRequested} x ${part.sparePartName}?`,
      inputLabel: 'Reason (optional)',
      variant: 'danger',
      confirmText: 'Reject',
    });
    if (notes === null) {
      return;
    }
    this.busy.set('part-' + part.id);
    this.partRequests.reject(part.id, notes.trim()).subscribe({
      next: (res) => this.afterPartDecision(res.description),
      error: (err) => this.failPartDecision(err),
    });
  }

  protected partsRequested(r: MaintenanceRequestDto): void {
    this.partsModalOpen.set(false);
    this.show(r);
  }

  private afterPartDecision(message: string): void {
    this.busy.set(null);
    notifyWorkflow(this.notify, message);
    this.load();
  }

  private failPartDecision(err: unknown): void {
    this.busy.set(null);
    this.notify.httpError(err);
    this.load();
  }

  private run(action: string, call: ReturnType<MaintenanceRequestService['diagnosis']>): void {
    this.busy.set(action);
    this.serverErrors.set({});
    call.subscribe({
      next: (res) => {
        this.busy.set(null);
        notifyWorkflow(this.notify, res.description);
        this.show(res.data);
      },
      error: (err) => {
        this.busy.set(null);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private show(r: MaintenanceRequestDto): void {
    this.request.set(r);
    this.tick.set(0);
    this.serverErrors.set({});
    if (r.canAssignTechnician) {
      this.assignForm.reset({ technicianId: r.assignedToId });
      if (!this.technicians().length) {
        this.requests.technicians().subscribe({
          next: (t) => this.technicians.set(t),
          error: (err) => this.notify.httpError(err, 'Could not load the technicians.'),
        });
      }
    }
    if (r.canUpdateDiagnosis) {
      this.diagnosisForm.reset({
        diagnosis: r.initialDiagnosis ?? '',
        estimatedCost: r.estimatedCost,
        actualHours: r.actualHours,
      });
    }
    if (r.canComplete) {
      this.completeForm.reset({ completionNotes: '', finalCost: r.estimatedCost, completionDate: todayIso() });
    }
  }
}
