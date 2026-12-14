import { Component, computed, input } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { DashboardSummary } from '../models/dashboard.models';

/** Second row: Financial, Human Resources, Distance and Warehouse cards (PHP "Financial, Fleet, Operations & Fuel Summary Row"). */
@Component({
  selector: 'app-module-summary-cards',
  imports: [MoneyPipe, DecimalPipe],
  templateUrl: './module-summary-cards.component.html',
})
export class ModuleSummaryCardsComponent {
  readonly summary = input.required<DashboardSummary>();

  protected readonly s = this.summary;
  protected readonly currency = computed(() => this.summary().finance.currency);
  protected readonly inventoryLabel = computed(() =>
    this.summary().inventory.source === 'SPARE_PARTS' ? 'Spare Parts' : 'Inventory Items',
  );
}
