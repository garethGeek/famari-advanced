import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { blankToNull, numberOrNull, todayIso } from '../../fleet/utils/fleet-form.utils';
import { FUEL_RECORD_TYPES, FuelRecordFuelType, FuelRecordRequest } from '../models/fuel-record.models';
import { FuelRecordService } from '../services/fuel-record.service';

const WHOLE_NUMBER = /^[0-9]+$/;

/** PHP view fuel/records/create (total = liters x price per liter, no decimals). Route: /fuel/records/new */
@Component({
  selector: 'app-fuel-record-form',
  imports: [DecimalPipe, ReactiveFormsModule, RouterLink, MoneyPipe, PageHeaderComponent, FieldErrorComponent],
  templateUrl: './fuel-record-form.component.html',
})
export class FuelRecordFormComponent implements OnInit {
  private readonly records = inject(FuelRecordService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly drivers = signal<Lookup[]>([]);
  protected readonly stations = signal<Lookup[]>([]);
  protected readonly fuelTypes = FUEL_RECORD_TYPES;

  protected readonly form = this.fb.group({
    vehicleId: this.fb.control<number | null>(null, Validators.required),
    driverId: this.fb.control<number | null>(null),
    fuelType: this.fb.control<FuelRecordFuelType | ''>('', Validators.required),
    liters: this.fb.control<number | null>(null, [Validators.required, Validators.min(1), Validators.pattern(WHOLE_NUMBER)]),
    pricePerLiter: this.fb.control<number | null>(null, [Validators.required, Validators.min(1), Validators.pattern(WHOLE_NUMBER)]),
    fuelDate: [todayIso(), Validators.required],
    fuelStation: ['', Validators.maxLength(255)],
    odometerReading: this.fb.control<number | null>(null, [Validators.min(0), Validators.pattern(WHOLE_NUMBER)]),
    notes: [''],
  });

  private readonly liters = toSignal(this.form.controls.liters.valueChanges, { initialValue: null });
  private readonly price = toSignal(this.form.controls.pricePerLiter.valueChanges, { initialValue: null });

  /** Auto-calculated total (TZS, whole numbers), as in the PHP form. */
  protected readonly total = computed(() => {
    const liters = Math.trunc(numberOrNull(this.liters()) ?? 0);
    const price = Math.trunc(numberOrNull(this.price()) ?? 0);
    return liters > 0 && price > 0 ? liters * price : 0;
  });
  protected readonly partial = computed(() => this.total() === 0 && (!!this.liters() || !!this.price()));

  ngOnInit(): void {
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (e) => this.notify.httpError(e) });
    this.lookups.drivers({ status: 'ACTIVE' }).subscribe({ next: (d) => this.drivers.set(d), error: (e) => this.notify.httpError(e) });
    this.lookups.fuelStations().subscribe({ next: (s) => this.stations.set(s), error: () => this.stations.set([]) });
  }

  /** Fills a suggested price when the price is still empty (PHP behaviour). */
  protected onFuelTypeChange(): void {
    const type = this.fuelTypes.find((t) => t.value === this.form.controls.fuelType.value);
    if (type && numberOrNull(this.form.controls.pricePerLiter.value) === null) {
      this.form.controls.pricePerLiter.setValue(type.suggestedPrice);
      this.notify.info(`Suggested ${type.label.toLowerCase()} price filled. You can adjust as needed.`);
    }
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notify.warning('Please fill in all required fields with valid values.');
      return;
    }
    const v = this.form.getRawValue();
    const body: FuelRecordRequest = {
      vehicleId: v.vehicleId,
      driverId: v.driverId,
      fuelType: v.fuelType,
      liters: numberOrNull(v.liters),
      pricePerLiter: numberOrNull(v.pricePerLiter),
      odometerReading: numberOrNull(v.odometerReading),
      fuelDate: v.fuelDate,
      fuelStation: blankToNull(v.fuelStation),
      notes: blankToNull(v.notes),
    };
    this.saving.set(true);
    this.serverErrors.set({});
    this.records.create(body).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/fuel/records']);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }
}
