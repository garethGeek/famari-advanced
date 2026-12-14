import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { PagedList } from '../../../shared/utils/paged-list';
import { Employee, EmployeeStats, Option } from '../models/hr.models';
import { EmployeeService } from '../services/employee.service';
import { departmentLabel, departmentOptions } from '../utils/departments';

/** PHP view hr/employees/index (summary cards, filters, table). Route: /hr/employees */
@Component({
  selector: 'app-employee-list',
  imports: [DatePipe, RouterLink, PageHeaderComponent, PaginationComponent, LoadingComponent, EmptyStateComponent, StatCardComponent],
  templateUrl: './employee-list.component.html',
})
export class EmployeeListComponent implements OnInit {
  private readonly employees = inject(EmployeeService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<Employee>((q) => this.employees.list(q), { size: 15, sortBy: 'createdAt', direction: 'desc' });
  protected readonly stats = signal<EmployeeStats | null>(null);
  protected readonly departments = signal<Option[]>(departmentOptions([]));
  protected readonly departmentLabel = departmentLabel;

  ngOnInit(): void {
    this.list.load();
    this.loadStats();
    this.employees.departments().subscribe({
      next: (d) => this.departments.set(departmentOptions(d)),
      error: (e) => this.notify.httpError(e),
    });
  }

  protected async remove(employee: Employee): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Confirm Delete',
      message: `Are you sure you want to delete ${employee.fullName}? Their attendance records are deleted too. This action cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete Employee',
    });
    if (!ok) {
      return;
    }
    this.employees.delete(employee.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadStats();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadStats(): void {
    this.employees.stats().subscribe({ next: (s) => this.stats.set(s), error: (e) => this.notify.httpError(e) });
  }
}
