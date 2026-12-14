import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Lookup } from '../../../core/models/api.models';
import { LookupService } from '../../../core/services/lookup.service';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { ATTENDANCE_STATUSES, Attendance, AttendanceRequest, AttendanceStatus } from '../models/hr.models';
import { AttendanceService } from '../services/attendance.service';
import { blankToNull, minutesToHm, timeHm, todayIso } from '../utils/hr-format';

/** Check-out must be after check-in (PHP form validation). */
function checkOutAfterCheckIn(group: AbstractControl): ValidationErrors | null {
  const inTime = group.get('checkInTime')?.value as string;
  const outTime = group.get('checkOutTime')?.value as string;
  return inTime && outTime && outTime <= inTime ? { checkOutBeforeCheckIn: true } : null;
}

function toMinutes(time: string): number {
  const [h, m] = time.split(':').map(Number);
  return h * 60 + m;
}

/** PHP views hr/attendance/create and edit. Routes: /hr/attendance/new, /hr/attendance/:id/edit */
@Component({
  selector: 'app-attendance-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent],
  templateUrl: './attendance-form.component.html',
})
export class AttendanceFormComponent implements OnInit {
  private readonly attendance = inject(AttendanceService);
  private readonly lookups = inject(LookupService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly id = input<string>();

  protected readonly statuses = ATTENDANCE_STATUSES;
  protected readonly employees = signal<Lookup[]>([]);
  protected readonly record = signal<Attendance | null>(null);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly isEdit = computed(() => !!this.id());

  protected readonly form = this.fb.group(
    {
      employeeId: this.fb.control<number | null>(null, Validators.required),
      attendanceDate: [todayIso(), Validators.required],
      status: this.fb.control<AttendanceStatus | null>(null, Validators.required),
      checkInTime: ['', Validators.required],
      checkOutTime: [''],
      notes: ['', Validators.maxLength(500)],
    },
    { validators: checkOutAfterCheckIn },
  );

  private readonly times = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });

  /** "8h 30m" between check-in and check-out (PHP working hours field). */
  protected readonly workingHours = computed(() => {
    const v = this.times();
    if (!v.checkInTime || !v.checkOutTime || v.checkOutTime <= v.checkInTime) {
      return '';
    }
    return minutesToHm(toMinutes(v.checkOutTime) - toMinutes(v.checkInTime));
  });

  ngOnInit(): void {
    this.lookups.employees({ activeOnly: !this.id() }).subscribe({
      next: (e) => this.employees.set(e),
      error: (err) => this.notify.httpError(err),
    });
    const id = this.id();
    if (!id) {
      const now = new Date();
      this.form.controls.checkInTime.setValue(`${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`);
      this.suggestStatus();
      return;
    }
    this.loading.set(true);
    this.attendance.get(id).subscribe({
      next: (a) => {
        this.record.set(a);
        this.form.patchValue({
          employeeId: a.employeeId,
          attendanceDate: a.attendanceDate,
          status: a.status,
          checkInTime: timeHm(a.checkInTime),
          checkOutTime: timeHm(a.checkOutTime),
          notes: a.notes ?? '',
        });
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the attendance record.');
        this.router.navigate(['/hr/attendance']);
      },
    });
  }

  /** PHP form: when no status is chosen, more than 30 minutes after 08:00 suggests Late, otherwise Present. */
  protected suggestStatus(): void {
    const checkIn = this.form.controls.checkInTime.value;
    if (!checkIn || this.form.controls.status.value) {
      return;
    }
    this.form.controls.status.setValue(toMinutes(checkIn) > 8 * 60 + 30 ? 'LATE' : 'PRESENT');
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notify.warning(this.form.hasError('checkOutBeforeCheckIn')
        ? 'Check-out time must be after check-in time.'
        : 'Please fill in all required fields with valid values.');
      return;
    }
    const v = this.form.getRawValue();
    const body: AttendanceRequest = {
      employeeId: v.employeeId,
      attendanceDate: v.attendanceDate,
      checkInTime: v.checkInTime,
      checkOutTime: blankToNull(v.checkOutTime),
      status: v.status,
      notes: blankToNull(v.notes),
    };
    const id = this.id();
    this.saving.set(true);
    this.serverErrors.set({});
    (id ? this.attendance.update(id, body) : this.attendance.create(body)).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/hr/attendance']);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }
}
