import { Component, input, output } from '@angular/core';

/**
 * Simple modal driven by a boolean.
 *   <app-modal [open]="showForm()" title="Add vehicle" size="lg" (closed)="showForm.set(false)">
 *     ...body...
 *     <ng-container footer>...buttons...</ng-container>
 *   </app-modal>
 */
@Component({
  selector: 'app-modal',
  template: `
    @if (open()) {
      <div class="modal-backdrop fade show"></div>
      <div class="modal fade show d-block" tabindex="-1" role="dialog" aria-modal="true" (keydown.escape)="closed.emit()">
        <div class="modal-dialog modal-dialog-scrollable" [class]="'modal-dialog modal-dialog-scrollable modal-' + size()">
          <div class="modal-content">
            <div class="modal-header">
              <h5 class="modal-title">{{ title() }}</h5>
              <button type="button" class="btn-close" aria-label="Close" (click)="closed.emit()"></button>
            </div>
            <div class="modal-body"><ng-content /></div>
            <div class="modal-footer"><ng-content select="[footer]" /></div>
          </div>
        </div>
      </div>
    }
  `,
})
export class ModalComponent {
  readonly open = input(false);
  readonly title = input('');
  /** sm | md | lg | xl */
  readonly size = input<'sm' | 'md' | 'lg' | 'xl'>('md');
  readonly closed = output<void>();
}
