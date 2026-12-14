import { Component, input } from '@angular/core';
import { MoneyPipe } from '../../../shared/pipes/money.pipe';
import { HumanizePipe } from '../../../shared/pipes/humanize.pipe';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { RequisitionItemDto, requisitionItemStatusColor } from './requisition.models';

/**
 * Items of a requisition with the total row.
 * "detail" = PHP show (name, type, description, quantity, prices, status);
 * "summary" = PHP approval queues (item, type, qty, unit, prices).
 */
@Component({
  selector: 'app-requisition-items-table',
  imports: [MoneyPipe, HumanizePipe, StatusBadgeComponent],
  template: `
    <div class="table-responsive">
      <table class="table align-middle mb-0" [class.table-sm]="variant() === 'summary'" [class.table-hover]="variant() === 'detail'">
        <thead>
          <tr>
            <th>{{ variant() === 'detail' ? 'Item Name' : 'Item' }}</th>
            <th>Type</th>
            @if (variant() === 'detail') {
              <th>Description</th>
              <th>Quantity</th>
            } @else {
              <th class="text-end">Qty</th>
              <th>Unit</th>
            }
            <th class="text-end">Unit Price</th>
            <th class="text-end">{{ variant() === 'detail' ? 'Total Price' : 'Total' }}</th>
            @if (variant() === 'detail') {
              <th>Status</th>
            }
          </tr>
        </thead>
        <tbody>
          @for (item of items(); track item.id) {
            <tr>
              <td class="fw-semibold">
                {{ item.itemName }}
                @if (item.remarks && variant() === 'detail') {
                  <div class="small text-muted fw-normal">{{ item.remarks }}</div>
                }
              </td>
              <td><span class="badge text-bg-light border">{{ item.itemType | humanize }}</span></td>
              @if (variant() === 'detail') {
                <td class="small">{{ item.description || '-' }}</td>
                <td>{{ item.quantity }} {{ item.unit }}</td>
              } @else {
                <td class="text-end">{{ item.quantity }}</td>
                <td>{{ item.unit }}</td>
              }
              <td class="text-end">{{ item.unitPrice | money }}</td>
              <td class="text-end fw-semibold">{{ item.totalPrice | money }}</td>
              @if (variant() === 'detail') {
                <td><app-status-badge [status]="item.status" [color]="itemColor(item.status)" /></td>
              }
            </tr>
          } @empty {
            <tr>
              <td [attr.colspan]="variant() === 'detail' ? 7 : 6" class="text-center text-muted py-4">No items in this requisition</td>
            </tr>
          }
        </tbody>
        <tfoot>
          <tr class="fw-bold">
            <td [attr.colspan]="5" class="text-end">{{ totalLabel() }}</td>
            <td class="text-end" [class.text-danger]="highlightTotal()">{{ total() | money }}</td>
            @if (variant() === 'detail') {
              <td></td>
            }
          </tr>
        </tfoot>
      </table>
    </div>
  `,
})
export class RequisitionItemsTableComponent {
  readonly items = input<RequisitionItemDto[]>([]);
  readonly total = input<number>(0);
  readonly variant = input<'detail' | 'summary'>('detail');
  readonly totalLabel = input('Total Amount:');
  readonly highlightTotal = input(false);
  protected readonly itemColor = requisitionItemStatusColor;
}
