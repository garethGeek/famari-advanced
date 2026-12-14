import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { ReportQuery, TrackingFuelReport, TrackingSummaryReport } from '../models/tracking.models';
import { TrackingReportService } from '../services/tracking-report.service';
import { isoDate } from '../utils/tracking-utils';
import { FuelReportComponent } from './fuel-report.component';
import { SummaryReportComponent } from './summary-report.component';

type ReportType = 'summary' | 'fuel';

/** Default period: the last 30 days (PHP default). */
const DEFAULT_DAYS = 30;

/** Tracking reports (PHP tracking/reports/index.blade.php and reports/fuel.blade.php). */
@Component({
  selector: 'app-tracking-reports',
  imports: [DecimalPipe, ReactiveFormsModule, PageHeaderComponent, StatCardComponent, LoadingComponent, SummaryReportComponent, FuelReportComponent],
  templateUrl: './tracking-reports.component.html',
})
export class TrackingReportsComponent implements OnInit {
  private readonly reports = inject(TrackingReportService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly vehicles = signal<Lookup[]>([]);
  protected readonly loading = signal(false);
  protected readonly type = signal<ReportType>('summary');
  protected readonly summary = signal<TrackingSummaryReport | null>(null);
  protected readonly fuel = signal<TrackingFuelReport | null>(null);
  protected readonly types: { value: ReportType; label: string }[] = [
    { value: 'summary', label: 'Summary report' },
    { value: 'fuel', label: 'Fuel report' },
  ];

  protected readonly filters = this.fb.group({
    vehicleId: this.fb.control<number | null>(null),
    startDate: [isoDate(new Date(Date.now() - DEFAULT_DAYS * 86_400_000)), Validators.required],
    endDate: [isoDate(), Validators.required],
    reportType: this.fb.control<ReportType>('summary'),
  });

  ngOnInit(): void {
    this.lookups.vehicles().subscribe({ next: (v) => this.vehicles.set(v), error: (err) => this.notify.httpError(err) });
    this.generate();
  }

  protected generate(): void {
    const f = this.filters.getRawValue();
    if (f.startDate && f.endDate && f.endDate < f.startDate) {
      this.notify.warning('The end date must be on or after the start date.');
      return;
    }
    const query: ReportQuery = { startDate: f.startDate || undefined, endDate: f.endDate || undefined, vehicleId: f.vehicleId };
    this.type.set(f.reportType);
    this.loading.set(true);
    const done = () => this.loading.set(false);
    const fail = (err: unknown) => {
      done();
      this.notify.httpError(err, 'Could not generate the report.');
    };
    if (f.reportType === 'fuel') {
      this.reports.fuel(query).subscribe({
        next: (r) => {
          this.fuel.set(r);
          done();
        },
        error: fail,
      });
    } else {
      this.reports.summary(query).subscribe({
        next: (r) => {
          this.summary.set(r);
          done();
        },
        error: fail,
      });
    }
  }

  protected print(): void {
    window.print();
  }
}
