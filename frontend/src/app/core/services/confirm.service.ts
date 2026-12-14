import { Injectable, signal } from '@angular/core';

export interface ConfirmOptions {
  title?: string;
  message: string;
  confirmText?: string;
  cancelText?: string;
  /** Bootstrap color of the confirm button. */
  variant?: 'danger' | 'primary' | 'warning' | 'success';
  /** When set, the dialog shows a text box and resolves with its value (empty string allowed). */
  inputLabel?: string;
  inputRequired?: boolean;
}

interface ConfirmState extends ConfirmOptions {
  resolve: (value: string | null) => void;
}

/**
 * Promise-based confirmation dialog (rendered by ConfirmDialogComponent in the layout).
 *   if (await this.confirm.ask({ message: 'Delete this vehicle?', variant: 'danger' })) { ... }
 *   const remarks = await this.confirm.prompt({ message: 'Reject requisition', inputLabel: 'Remarks', inputRequired: true });
 */
@Injectable({ providedIn: 'root' })
export class ConfirmService {
  readonly state = signal<ConfirmState | null>(null);

  ask(options: ConfirmOptions): Promise<boolean> {
    return this.open({ ...options, inputLabel: undefined }).then((v) => v !== null);
  }

  /** Resolves with the typed text, or null when cancelled. */
  prompt(options: ConfirmOptions & { inputLabel: string }): Promise<string | null> {
    return this.open(options);
  }

  close(value: string | null): void {
    const current = this.state();
    this.state.set(null);
    current?.resolve(value);
  }

  private open(options: ConfirmOptions): Promise<string | null> {
    return new Promise((resolve) => this.state.set({ ...options, resolve }));
  }
}
