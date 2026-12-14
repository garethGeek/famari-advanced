import { Component, computed, input } from '@angular/core';
import { AbstractControl } from '@angular/forms';

/**
 * Message under an input: client-side validator errors once touched, or the server's message.
 *   <app-field-error [control]="form.controls.email" [server]="serverErrors()['email']" />
 */
@Component({
  selector: 'app-field-error',
  template: `
    @if (message(); as m) {
      <div class="invalid-feedback d-block">{{ m }}</div>
    }
  `,
})
export class FieldErrorComponent {
  readonly control = input<AbstractControl | null>(null);
  readonly server = input<string | undefined>(undefined);
  readonly label = input('This field');
  /** Bump this (e.g. a submit counter) so the message recomputes after markAllAsTouched(). */
  readonly tick = input<number>(0);

  protected readonly message = computed(() => {
    this.tick();
    const server = this.server();
    if (server) {
      return server;
    }
    const c = this.control();
    if (!c || !c.errors || !(c.touched || c.dirty)) {
      return '';
    }
    const e = c.errors;
    const label = this.label();
    if (e['required']) return `${label} is required.`;
    if (e['email']) return 'Enter a valid email address.';
    if (e['minlength']) return `${label} must have at least ${e['minlength'].requiredLength} characters.`;
    if (e['maxlength']) return `${label} must have at most ${e['maxlength'].requiredLength} characters.`;
    if (e['min']) return `${label} must be at least ${e['min'].min}.`;
    if (e['max']) return `${label} must be at most ${e['max'].max}.`;
    if (e['pattern']) return `${label} has an invalid format.`;
    if (e['mismatch']) return 'The values do not match.';
    return `${label} is invalid.`;
  });
}
