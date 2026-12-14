import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { ConfirmService } from '../../../core/services/confirm.service';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { PagedList } from '../../../shared/utils/paged-list';
import {
  ATTENDANCE_STATUSES, ATTENDANCE_STATUS_COLORS, Attendance, AttendanceFilter, AttendanceStats, Option, optionLabel,
} from '../models/hr.models';
import { AttendanceService } from '../services/attendance.service';
import { EmployeeService } from '../services/employee.service';
import { departmentLabel, departmentOptions } from '../utils/departments';
import { blankToNull, compactTimestamp, downloadCsv, firstOfMonthIso, initials, minutesToHm, timeHm, todayIso } from '../utils/hr-format';

const STATS_REFRESH_MS = 5 * 60 * 1000;

/** PHP view hr/attendance (today's cards, filters, records, CSV export). Route: /hr/attendance */
@Component({
  selector: 'app-attendance-list',
  imports: [
    DatePipe, ReactiveFormsModule, RouterLink, PageHeaderComponent, PaginationComponent, LoadingComponent,
    EmptyStateComponent, StatCardComponent,
  ],
  templateUrl: './attendance-list.component.html',
})
export class AttendanceListComponent implements OnInit {
  private readonly attendance = inject(AttendanceService);
  private readonly employeeService = inject(EmployeeService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly list = new PagedList<Attendance>((q) => this.attendance.list(q), { size: 50 });
  protected readonly stats = signal<AttendanceStats | null>(null);
  protected readonly employees = signal<Lookup[]>([]);
  protected readonly departments = signal<Option[]>(departmentOptions([]));
  protected readonly exporting = signal(false);

  protected readonly filters = this.fb.group({
    startDate: [firstOfMonthIso()],
    endDate: [todayIso()],
    department: [''],
    employeeId: [''],
  });

  protected readonly statusColors = ATTENDANCE_STATUS_COLORS;
  protected readonly statusLabel = (s: string) => optionLabel(ATTENDANCE_STATUSES, s);
  protected readonly departmentLabel = departmentLabel;
  protected readonly initials = initials;
  protected readonly timeHm = timeHm;
  protected readonly minutesToHm = minutesToHm;

  ngOnInit(): void {
    const q = this.route.snapshot.queryParamMap;
    this.filters.patchValue({
      startDate: q.get('startDate') ?? firstOfMonthIso(),
      endDate: q.get('endDate') ?? todayIso(),
      department: q.get('department') ?? '',
      employeeId: q.get('employeeId') ?? '',
    });
    this.applyFilters();
    this.loadStats();
    const timer = setInterval(() => this.loadStats(true), STATS_REFRESH_MS);
    this.destroyRef.onDestroy(() => clearInterval(timer));

    this.lookups.employees({ activeOnly: false }).subscribe({ next: (e) => this.employees.set(e), error: (e) => this.notify.httpError(e) });
    this.employeeService.departments().subscribe({
      next: (d) => this.departments.set(departmentOptions(d)),
      error: (e) => this.notify.httpError(e),
    });
  }

  protected applyFilters(): void {
    const f = this.currentFilter();
    if (f.startDate && f.endDate && f.endDate < f.startDate) {
      this.notify.warning('End date must be on or after the start date.');
      return;
    }
    this.list.patch({ ...f, page: 0 });
  }

  protected resetFilters(): void {
    this.filters.reset({ startDate: firstOfMonthIso(), endDate: todayIso(), department: '', employeeId: '' });
    this.list.query.set({ page: 0, size: 50 });
    this.applyFilters();
  }

  protected exportCsv(): void {
    const f = this.currentFilter();
    this.exporting.set(true);
    this.attendance.exportRows(f).subscribe({
      next: (rows) => {
        this.exporting.set(false);
        const start = f.startDate ?? firstOfMonthIso();
        const end = f.endDate ?? todayIso();
        downloadCsv(
          `attendance_${start}_to_${end}_${compactTimestamp()}.csv`,
          ['Employee Number', 'Employee Name', 'Department', 'Date', 'Check In', 'Check Out', 'Hours Worked', 'Status', 'Source', 'Device', 'Notes'],
          rows.map((r) => [r.employeeNumber, r.employeeName, r.department, r.date, r.checkIn, r.checkOut, r.hoursWorked, r.status, r.source, r.device, r.notes]),
        );
        this.notify.success(`Exported ${rows.length} attendance record(s).`);
      },
      error: (err) => {
        this.exporting.set(false);
        this.notify.httpError(err, 'Could not export the attendance records.');
      },
    });
  }

  protected async remove(a: Attendance): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete attendance record',
      message: `Are you sure you want to delete the attendance record of ${a.employeeName} on ${a.attendanceDate}?`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.attendance.delete(a.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadStats();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private currentFilter(): AttendanceFilter {
    const v = this.filters.getRawValue();
    return {
      startDate: blankToNull(v.startDate) ?? undefined,
      endDate: blankToNull(v.endDate) ?? undefined,
      department: blankToNull(v.department) ?? undefined,
      employeeId: blankToNull(v.employeeId) ?? undefined,
    };
  }

  private loadStats(silent = false): void {
    this.attendance.stats().subscribe({
      next: (s) => this.stats.set(s),
      error: (e) => {
        if (!silent) {
          this.notify.httpError(e);
        }
      },
    });
  }
}
