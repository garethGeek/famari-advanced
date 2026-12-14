import { Component, OnInit, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { Employee, EmployeeAttendanceSummary } from '../models/hr.models';
import { EmployeeService } from '../services/employee.service';
import { ZktecoDeviceService } from '../services/zkteco-device.service';
import { departmentLabel } from '../utils/departments';
import { firstOfMonthIso, initials, minutesToHm, timeAgo, todayIso } from '../utils/hr-format';

/** PHP view hr/employees/show. Route: /hr/employees/:id */
@Component({
  selector: 'app-employee-detail',
  imports: [DatePipe, FormsModule, RouterLink, MoneyPipe, PageHeaderComponent, LoadingComponent, StatCardComponent],
  templateUrl: './employee-detail.component.html',
})
export class EmployeeDetailComponent implements OnInit {
  private readonly employees = inject(EmployeeService);
  private readonly devices = inject(ZktecoDeviceService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);

  readonly id = input.required<string>();

  protected readonly employee = signal<Employee | null>(null);
  protected readonly summary = signal<EmployeeAttendanceSummary | null>(null);
  protected readonly loading = signal(true);
  protected readonly summaryLoading = signal(false);
  protected readonly generating = signal(false);
  protected startDate = firstOfMonthIso();
  protected endDate = todayIso();

  protected readonly departmentLabel = departmentLabel;
  protected readonly initials = initials;
  protected readonly minutesToHm = minutesToHm;
  protected readonly timeAgo = timeAgo;

  ngOnInit(): void {
    this.load();
    this.loadSummary();
  }

  protected loadSummary(): void {
    this.summaryLoading.set(true);
    this.employees.attendanceSummary(this.id(), this.startDate, this.endDate).subscribe({
      next: (s) => {
        this.summary.set(s);
        this.summaryLoading.set(false);
      },
      error: (err) => {
        this.summaryLoading.set(false);
        this.notify.httpError(err, 'Could not load the attendance summary.');
      },
    });
  }

  protected async generateCredentials(e: Employee): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Generate biometric credentials',
      message: `Generate the missing biometric ID, card number and device password for ${e.fullName}? Existing values are kept.`,
      variant: 'primary',
      confirmText: 'Generate',
    });
    if (!ok) {
      return;
    }
    this.generating.set(true);
    this.devices.generateCredentials(e.id).subscribe({
      next: (c) => {
        this.generating.set(false);
        this.notify.success(`Biometric credentials generated for ${c.employeeName}`);
        this.load();
      },
      error: (err) => {
        this.generating.set(false);
        this.notify.httpError(err);
      },
    });
  }

  protected async remove(e: Employee): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Confirm Delete',
      message: `Are you sure you want to delete ${e.fullName}? Their attendance records are deleted too. This action cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete Employee',
    });
    if (!ok) {
      return;
    }
    this.employees.delete(e.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.router.navigate(['/hr/employees']);
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private load(): void {
    this.employees.get(this.id()).subscribe({
      next: (e) => {
        this.employee.set(e);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the employee.');
        this.router.navigate(['/hr/employees']);
      },
    });
  }
}
