import { Component, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ConfirmService } from '../../../core/services/confirm.service';

/** Renders ConfirmService requests. Placed once in the root component. */
@Component({
  selector: 'app-confirm-dialog',
  imports: [FormsModule],
  template: `
    @if (confirm.state(); as s) {
      <div class="modal-backdrop fade show"></div>
      <div class="modal fade show d-block" tabindex="-1" role="dialog" aria-modal="true" (keydown.escape)="cancel()">
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content">
            <div class="modal-header">
              <h5 class="modal-title">{{ s.title || 'Please confirm' }}</h5>
              <button type="button" class="btn-close" aria-label="Close" (click)="cancel()"></button>
            </div>
            <div class="modal-body">
              <p class="mb-0" style="white-space: pre-line">{{ s.message }}</p>
              @if (s.inputLabel) {
                <label class="form-label mt-3" for="confirm-input">{{ s.inputLabel }}</label>
                <textarea id="confirm-input" class="form-control" rows="3" [(ngModel)]="text"></textarea>
              }
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-light" (click)="cancel()">{{ s.cancelText || 'Cancel' }}</button>
              <button
                type="button"
                class="btn"
                [class]="'btn btn-' + (s.variant || 'primary')"
                [disabled]="s.inputLabel && s.inputRequired && !text().trim()"
                (click)="ok()"
              >
                {{ s.confirmText || 'Confirm' }}
              </button>
            </div>
          </div>
        </div>
      </div>
    }
  `,
})
export class ConfirmDialogComponent {
  protected readonly confirm = inject(ConfirmService);
  protected readonly text = signal('');

  constructor() {
    effect(() => {
      if (this.confirm.state()) {
        this.text.set('');
      }
    });
  }

  protected ok(): void {
    this.confirm.close(this.text());
  }

  protected cancel(): void {
    this.confirm.close(null);
  }
}
