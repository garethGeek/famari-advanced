import { Component, OnInit, inject, signal } from '@angular/core';
import { SlicePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { CustomerFormModalComponent } from '../customer-form/customer-form-modal.component';
import { CUSTOMER_STATUSES, CUSTOMER_TYPES, CustomerDto } from '../models/customer.models';
import { CustomerService } from '../services/customer.service';

/** PHP customers/index.blade.php (create/edit forms open in a modal). */
@Component({
  selector: 'app-customer-list',
  imports: [
    SlicePipe,
    RouterLink,
    PageHeaderComponent,
    PaginationComponent,
    LoadingComponent,
    EmptyStateComponent,
    StatusBadgeComponent,
    HumanizePipe,
    CustomerFormModalComponent,
  ],
  templateUrl: './customer-list.component.html',
})
export class CustomerListComponent implements OnInit {
  private readonly customers = inject(CustomerService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly types = CUSTOMER_TYPES;
  protected readonly statuses = CUSTOMER_STATUSES;
  protected readonly list = new PagedList<CustomerDto>((q) => this.customers.list(q), { sortBy: 'createdAt', direction: 'desc' });

  protected readonly formOpen = signal(false);
  protected readonly editing = signal<CustomerDto | null>(null);

  ngOnInit(): void {
    this.list.load();
  }

  protected openCreate(): void {
    this.editing.set(null);
    this.formOpen.set(true);
  }

  protected openEdit(customer: CustomerDto): void {
    this.editing.set(customer);
    this.formOpen.set(true);
  }

  protected onSaved(): void {
    this.formOpen.set(false);
    this.list.load();
  }

  protected async remove(customer: CustomerDto): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete customer',
      message: `Are you sure you want to delete ${customer.name}? This cannot be undone.`,
      variant: 'danger',
      confirmText: 'Delete',
    });
    if (!ok) {
      return;
    }
    this.customers.delete(customer.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
      },
      error: (err) => this.notify.httpError(err),
    });
  }
}
