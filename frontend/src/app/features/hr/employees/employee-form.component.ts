import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { Employee, EmployeeRequest, Option } from '../models/hr.models';
import { EmployeeService } from '../services/employee.service';
import { departmentOptions } from '../utils/departments';
import { blankToNull, numberOrNull, todayIso } from '../utils/hr-format';

/** PHP views hr/employees/create and edit. Routes: /hr/employees/new, /hr/employees/:id/edit */
@Component({
  selector: 'app-employee-form',
  imports: [ReactiveFormsModule, RouterLink, PageHeaderComponent, FieldErrorComponent, LoadingComponent],
  templateUrl: './employee-form.component.html',
})
export class EmployeeFormComponent implements OnInit {
  private readonly employees = inject(EmployeeService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly id = input<string>();

  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);
  protected readonly isEdit = computed(() => !!this.id());
  protected readonly nextNumber = signal<string>('');
  protected readonly departments = signal<Option[]>(departmentOptions([]));

  protected readonly form = this.fb.group({
    firstName: ['', [Validators.required, Validators.maxLength(255)]],
    lastName: ['', [Validators.required, Validators.maxLength(255)]],
    employeeNumber: ['', Validators.maxLength(50)],
    department: ['', [Validators.required, Validators.maxLength(100)]],
    position: ['', [Validators.required, Validators.maxLength(100)]],
    hireDate: [todayIso(), Validators.required],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
    phone: ['', Validators.maxLength(20)],
    basicSalary: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
    hourlyRate: this.fb.control<number | null>(null, Validators.min(0)),
    bankAccountNumber: ['', Validators.maxLength(50)],
    taxId: ['', Validators.maxLength(50)],
    isActive: [true],
  });

  ngOnInit(): void {
    this.employees.departments().subscribe({
      next: (d) => this.departments.set(departmentOptions(d)),
      error: (e) => this.notify.httpError(e),
    });
    const id = this.id();
    if (!id) {
      this.employees.nextNumber().subscribe({
        next: (n) => this.nextNumber.set(n.nextEmployeeNumber),
        error: (e) => this.notify.httpError(e),
      });
      return;
    }
    this.form.controls.employeeNumber.addValidators(Validators.required);
    this.loading.set(true);
    this.employees.get(id).subscribe({
      next: (e) => {
        this.patch(e);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.notify.httpError(err, 'Could not load the employee.');
        this.router.navigate(['/hr/employees']);
      },
    });
  }

  protected save(): void {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notify.warning('Please fill in all required fields with valid values.');
      return;
    }
    const v = this.form.getRawValue();
    const body: EmployeeRequest = {
      employeeNumber: this.isEdit() ? blankToNull(v.employeeNumber) : null,
      firstName: v.firstName.trim(),
      lastName: v.lastName.trim(),
      email: v.email.trim(),
      phone: blankToNull(v.phone),
      department: v.department,
      position: v.position.trim(),
      hireDate: v.hireDate,
      basicSalary: numberOrNull(v.basicSalary),
      hourlyRate: numberOrNull(v.hourlyRate),
      bankAccountNumber: blankToNull(v.bankAccountNumber),
      taxId: blankToNull(v.taxId),
      isActive: v.isActive,
    };
    const id = this.id();
    this.saving.set(true);
    this.serverErrors.set({});
    (id ? this.employees.update(id, body) : this.employees.create(body)).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(r.description);
        this.router.navigate(['/hr/employees', r.data.id]);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private patch(e: Employee): void {
    if (e.department && !this.departments().some((d) => d.value === e.department)) {
      this.departments.update((list) => [...list, { value: e.department, label: e.department }]);
    }
    this.form.patchValue({
      firstName: e.firstName,
      lastName: e.lastName,
      employeeNumber: e.employeeNumber,
      department: e.department,
      position: e.position,
      hireDate: e.hireDate,
      email: e.email,
      phone: e.phone ?? '',
      basicSalary: e.basicSalary,
      hourlyRate: e.hourlyRate,
      bankAccountNumber: e.bankAccountNumber ?? '',
      taxId: e.taxId ?? '',
      isActive: e.isActive,
    });
  }
}
