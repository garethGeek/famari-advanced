import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { EMPTY, expand, reduce } from 'rxjs';
import { NotificationService } from '../../../core/services/notification.service';
import { fieldErrors } from '../../../core/utils/error.utils';
import { FieldErrorComponent } from '../../../shared/components/field-error/field-error.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { ModalComponent } from '../../../shared/components/modal/modal.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { Employee, Option, PAYROLL_TYPES, PayrollLineRequest, PayrollPreview, PayrollRequest, PayrollType } from '../models/hr.models';
import { EmployeeService } from '../services/employee.service';
import { PayrollService } from '../services/payroll.service';
import { departmentLabel, departmentOptions } from '../utils/departments';
import { blankToNull, numberOrNull } from '../utils/hr-format';

type LineField = Exclude<keyof PayrollLineRequest, 'employeeId'>;

const LINE_FIELDS: { key: LineField; label: string; hint: string }[] = [
  { key: 'basicPay', label: 'Basic Pay', hint: 'Default: basic salary (regular payroll), otherwise 0' },
  { key: 'overtimeHours', label: 'Overtime Hours', hint: 'Default: overtime recorded in attendance (regular / overtime payroll)' },
  { key: 'allowances', label: 'Allowances', hint: '' },
  { key: 'bonus', label: 'Bonus', hint: '' },
  { key: 'commission', label: 'Commission', hint: '' },
  { key: 'taxDeduction', label: 'Tax Deduction', hint: '' },
  { key: 'nssfDeduction', label: 'NSSF Deduction', hint: '' },
  { key: 'nhifDeduction', label: 'NHIF Deduction', hint: '' },
  { key: 'otherDeductions', label: 'Other Deductions', hint: '' },
];

/** PHP view hr/payroll/create (payroll information, employee selection, details dialog, summary). Route: /hr/payroll/new */
@Component({
  selector: 'app-payroll-form',
  imports: [ReactiveFormsModule, RouterLink, MoneyPipe, PageHeaderComponent, FieldErrorComponent, LoadingComponent, ModalComponent],
  templateUrl: './payroll-form.component.html',
})
export class PayrollFormComponent implements OnInit {
  private readonly payroll = inject(PayrollService);
  private readonly employeeService = inject(EmployeeService);
  private readonly notify = inject(NotificationService);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly types = PAYROLL_TYPES;
  protected readonly lineFields = LINE_FIELDS;
  protected readonly departmentLabel = departmentLabel;

  protected readonly employees = signal<Employee[]>([]);
  protected readonly departments = signal<Option[]>(departmentOptions([]));
  protected readonly loadingEmployees = signal(true);
  protected readonly department = signal('');
  protected readonly includeAll = signal(true);
  protected readonly selected = signal<Set<number>>(new Set());
  protected readonly lines = signal<Map<number, PayrollLineRequest>>(new Map());
  protected readonly preview = signal<PayrollPreview | null>(null);
  protected readonly previewing = signal(false);
  protected readonly saving = signal(false);
  protected readonly serverErrors = signal<Record<string, string>>({});
  protected readonly tick = signal(0);

  /** Employee whose details dialog is open. */
  protected readonly editing = signal<Employee | null>(null);

  protected readonly form = this.fb.group({
    payPeriodStart: ['', Validators.required],
    payPeriodEnd: ['', Validators.required],
    payDate: ['', Validators.required],
    payrollType: this.fb.control<PayrollType | null>(null, Validators.required),
    notes: ['', Validators.maxLength(2000)],
  });

  protected readonly lineForm = this.fb.group({
    basicPay: this.fb.control<number | null>(null, Validators.min(0)),
    overtimeHours: this.fb.control<number | null>(null, Validators.min(0)),
    allowances: this.fb.control<number | null>(null, Validators.min(0)),
    bonus: this.fb.control<number | null>(null, Validators.min(0)),
    commission: this.fb.control<number | null>(null, Validators.min(0)),
    taxDeduction: this.fb.control<number | null>(null, Validators.min(0)),
    nssfDeduction: this.fb.control<number | null>(null, Validators.min(0)),
    nhifDeduction: this.fb.control<number | null>(null, Validators.min(0)),
    otherDeductions: this.fb.control<number | null>(null, Validators.min(0)),
  });

  /** Active employees of the chosen department. */
  protected readonly visible = computed(() => {
    const dept = this.department();
    return this.employees().filter((e) => !dept || e.department === dept);
  });

  protected readonly payingCount = computed(() =>
    this.includeAll() ? this.visible().length : this.visible().filter((e) => this.selected().has(e.id)).length,
  );

  protected readonly allSelected = computed(() => this.visible().length > 0 && this.visible().every((e) => this.selected().has(e.id)));

  ngOnInit(): void {
    this.form.valueChanges.subscribe(() => this.preview.set(null));
    this.employeeService.departments().subscribe({
      next: (d) => this.departments.set(departmentOptions(d)),
      error: (e) => this.notify.httpError(e),
    });
    let page = 0;
    const query = () => ({ status: 'active', size: 500, page, sortBy: 'firstName', direction: 'asc' as const });
    this.employeeService.list(query()).pipe(
      expand((res) => {
        if (!res.hasNext) {
          return EMPTY;
        }
        page += 1;
        return this.employeeService.list(query());
      }),
      reduce((all, res) => [...all, ...(res.data ?? [])], [] as Employee[]),
    ).subscribe({
      next: (all) => {
        this.employees.set(all);
        this.loadingEmployees.set(false);
      },
      error: (err) => {
        this.loadingEmployees.set(false);
        this.notify.httpError(err, 'Could not load the employees.');
      },
    });
  }

  protected setDepartment(value: string): void {
    this.department.set(value);
    this.preview.set(null);
  }

  protected setIncludeAll(value: boolean): void {
    this.includeAll.set(value);
    this.preview.set(null);
  }

  protected toggle(id: number, checked: boolean): void {
    this.selected.update((s) => {
      const next = new Set(s);
      if (checked) {
        next.add(id);
      } else {
        next.delete(id);
      }
      return next;
    });
    this.preview.set(null);
  }

  protected toggleAll(checked: boolean): void {
    this.selected.update((s) => {
      const next = new Set(s);
      for (const e of this.visible()) {
        if (checked) {
          next.add(e.id);
        } else {
          next.delete(e.id);
        }
      }
      return next;
    });
    this.preview.set(null);
  }

  protected hasDetails(id: number): boolean {
    return this.lines().has(id);
  }

  protected editDetails(e: Employee): void {
    const line = this.lines().get(e.id);
    this.lineForm.reset({
      basicPay: line?.basicPay ?? null,
      overtimeHours: line?.overtimeHours ?? null,
      allowances: line?.allowances ?? null,
      bonus: line?.bonus ?? null,
      commission: line?.commission ?? null,
      taxDeduction: line?.taxDeduction ?? null,
      nssfDeduction: line?.nssfDeduction ?? null,
      nhifDeduction: line?.nhifDeduction ?? null,
      otherDeductions: line?.otherDeductions ?? null,
    });
    this.editing.set(e);
  }

  protected saveDetails(): void {
    const e = this.editing();
    if (!e) {
      return;
    }
    if (this.lineForm.invalid) {
      this.lineForm.markAllAsTouched();
      this.notify.warning('Amounts cannot be negative.');
      return;
    }
    const v = this.lineForm.getRawValue();
    const line: PayrollLineRequest = { employeeId: e.id };
    let any = false;
    for (const f of LINE_FIELDS) {
      const n = numberOrNull(v[f.key]);
      line[f.key] = n;
      any = any || n !== null;
    }
    this.lines.update((m) => {
      const next = new Map(m);
      if (any) {
        next.set(e.id, line);
      } else {
        next.delete(e.id);
      }
      return next;
    });
    if (!this.includeAll()) {
      this.toggle(e.id, true);
    }
    this.editing.set(null);
    this.preview.set(null);
  }

  protected runPreview(): void {
    const body = this.buildRequest();
    if (!body) {
      return;
    }
    this.previewing.set(true);
    this.payroll.preview(body).subscribe({
      next: (p) => {
        this.previewing.set(false);
        this.preview.set(p);
      },
      error: (err) => {
        this.previewing.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  protected save(): void {
    const body = this.buildRequest();
    if (!body) {
      return;
    }
    this.saving.set(true);
    this.serverErrors.set({});
    this.payroll.create(body).subscribe({
      next: (r) => {
        this.saving.set(false);
        this.notify.success(`${r.description} ${r.data.summary.payrollNumber} is pending processing.`);
        this.router.navigate(['/hr/payroll']);
      },
      error: (err) => {
        this.saving.set(false);
        this.serverErrors.set(fieldErrors(err));
        this.notify.httpError(err);
      },
    });
  }

  private buildRequest(): PayrollRequest | null {
    this.tick.update((n) => n + 1);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notify.warning('Please fill in the payroll information.');
      return null;
    }
    const v = this.form.getRawValue();
    if (v.payPeriodEnd < v.payPeriodStart) {
      this.notify.warning('Pay period end must be on or after the pay period start.');
      return null;
    }
    const visibleIds = new Set(this.visible().map((e) => e.id));
    let employees: PayrollLineRequest[];
    if (this.includeAll()) {
      employees = [...this.lines().values()].filter((l) => visibleIds.has(l.employeeId));
    } else {
      const ids = [...this.selected()].filter((id) => visibleIds.has(id));
      if (!ids.length) {
        this.notify.warning('Select at least one employee.');
        return null;
      }
      employees = ids.map((id) => this.lines().get(id) ?? { employeeId: id });
    }
    return {
      payPeriodStart: v.payPeriodStart,
      payPeriodEnd: v.payPeriodEnd,
      payDate: v.payDate,
      payrollType: v.payrollType as PayrollType,
      department: blankToNull(this.department()),
      includeAllEmployees: this.includeAll(),
      employees,
      notes: blankToNull(v.notes),
    };
  }
}
