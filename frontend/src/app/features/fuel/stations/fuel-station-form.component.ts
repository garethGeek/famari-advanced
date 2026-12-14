import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { MapComponent } from '../../../shared/components/map/map.component';
import { LatLng, MapMarker } from '../../../shared/components/map/map.models';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { blankToNull, numberOrNull } from '../../fleet/utils/fleet-form.utils';
import { FUEL_STATION_BRANDS, FUEL_STATION_SERVICES, FuelStationRequest } from '../models/fuel-station.models';
import { FuelStationService } from '../services/fuel-station.service';

/** PHP view fuel/stations/create. Route: /fuel/stations/new */
@Component({
  selector: 'app-fuel-station-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, MapComponent],
  templateUrl: './fuel-station-form.component.html',
})
export class FuelStationFormComponent {
  private readonly stations = inject(FuelStationService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly brands = FUEL_STATION_BRANDS;
  protected readonly serviceOptions = FUEL_STATION_SERVICES;

  protected readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(255)]],
    brand: [''],
    phone: ['', Validators.maxLength(20)],
    address: ['', [Validators.required, Validators.maxLength(255)]],
    city: ['', [Validators.required, Validators.maxLength(255)]],
    state: ['', Validators.maxLength(255)],
    postalCode: ['', Validators.maxLength(20)],
    currentDieselPrice: this.fb.control<number | null>(null, Validators.min(0)),
    currentPetrolPrice: this.fb.control<number | null>(null, Validators.min(0)),
    latitude: this.fb.control<number | null>(null, [Validators.min(-90), Validators.max(90)]),
    longitude: this.fb.control<number | null>(null, [Validators.min(-180), Validators.max(180)]),
    services: this.fb.control<string[]>([]),
    notes: [''],
  });

  private readonly lat = toSignal(this.form.controls.latitude.valueChanges, { initialValue: null });
  private readonly lng = toSignal(this.form.controls.longitude.valueChanges, { initialValue: null });

  /** Marker of the picked location. */
  protected readonly picked = computed<MapMarker[]>(() => {
    const lat = numberOrNull(this.lat());
    const lng = numberOrNull(this.lng());
    return lat !== null && lng !== null ? [{ lat, lng, label: 'Station location' }] : [];
  });

  protected toggleService(value: string, checked: boolean): void {
    const current = this.form.controls.services.value;
    this.form.controls.services.setValue(checked ? [...current, value] : current.filter((s) => s !== value));
  }

  protected setLocation(point: LatLng): void {
    this.form.patchValue({ latitude: Number(point.lat.toFixed(6)), longitude: Number(point.lng.toFixed(6)) });
  }

  protected clearLocation(): void {
    this.form.patchValue({ latitude: null, longitude: null });
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notify.warning('Please fill in all required fields.');
      return;
    }
    const v = this.form.getRawValue();
    const latitude = numberOrNull(v.latitude);
    const longitude = numberOrNull(v.longitude);
    if ((latitude === null) !== (longitude === null)) {
      this.notify.warning('Enter both latitude and longitude, or leave both empty.');
      return;
    }
    const body: FuelStationRequest = {
      name: v.name.trim(),
      brand: blankToNull(v.brand),
      address: v.address.trim(),
      city: v.city.trim(),
      state: blankToNull(v.state),
      postalCode: blankToNull(v.postalCode),
      phone: blankToNull(v.phone),
      latitude,
      longitude,
      currentDieselPrice: numberOrNull(v.currentDieselPrice),
      currentPetrolPrice: numberOrNull(v.currentPetrolPrice),
      services: v.services,
      notes: blankToNull(v.notes),
    };
    this.saving.set(true);
    this.serverErrors.set({});
    this.stations.create(body).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/fuel/stations']);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }
}
