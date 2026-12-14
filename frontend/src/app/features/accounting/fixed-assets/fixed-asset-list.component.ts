import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { PagedList } from '../../../shared/utils/paged-list';
import { FixedAsset, FixedAssetSummary } from '../models/accounting.models';
import { FixedAssetService } from '../services/fixed-asset.service';

/** PHP view accounting/fixed-assets/index (4 cards, asset register, delete). Route: /accounting/fixed-assets */
@Component({
  selector: 'app-fixed-asset-list',
  imports: [DatePipe, MoneyPipe, PageHeaderComponent, StatCardComponent, StatusBadgeComponent, PaginationComponent, LoadingComponent, EmptyStateComponent],
  templateUrl: './fixed-asset-list.component.html',
})
export class FixedAssetListComponent implements OnInit {
  private readonly assets = inject(FixedAssetService);
  private readonly notify = inject(NotificationService);
  private readonly confirm = inject(ConfirmService);

  protected readonly list = new PagedList<FixedAsset>((q) => this.assets.list(q), { sortBy: 'assetCode', direction: 'asc', size: 20 });
  protected readonly summary = signal<FixedAssetSummary | null>(null);

  ngOnInit(): void {
    this.list.load();
    this.loadSummary();
  }

  protected statusColor(status: string): string {
    return status === 'ACTIVE' ? 'success' : status === 'DISPOSED' ? 'danger' : 'secondary';
  }

  protected async remove(asset: FixedAsset): Promise<void> {
    const ok = await this.confirm.ask({
      title: 'Delete asset',
      message: `Are you sure you want to delete asset ${asset.assetCode} - ${asset.assetName}? Its depreciation history is removed too; posted depreciation journals stay in the ledger.`,
      confirmText: 'Delete',
      variant: 'danger',
    });
    if (!ok) {
      return;
    }
    this.assets.delete(asset.id).subscribe({
      next: (r) => {
        this.notify.success(r.description);
        this.list.load();
        this.loadSummary();
      },
      error: (err) => this.notify.httpError(err),
    });
  }

  private loadSummary(): void {
    this.assets.summary().subscribe({ next: (s) => this.summary.set(s), error: (e) => this.notify.httpError(e) });
  }
}
