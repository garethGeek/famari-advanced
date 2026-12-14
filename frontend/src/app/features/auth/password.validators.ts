import { AbstractControl, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';

/** Same rule as the API (SecurityConstants.PASSWORD_REGEX): 8+ characters with a letter and a digit. */
export const PASSWORD_PATTERN = /^(?=.*[A-Za-z])(?=.*\d).{8,100}$/;
export const PASSWORD_HINT = 'At least 8 characters, with a letter and a number.';
export const passwordValidators = [Validators.required, Validators.pattern(PASSWORD_PATTERN)];

/** Group validator: sets "mismatch" on the confirmation control when it differs. */
export function matchFields(field: string, confirmField: string): ValidatorFn {
  return (group: AbstractControl): ValidationErrors | null => {
    const a = group.get(field);
    const b = group.get(confirmField);
    if (!a || !b) {
      return null;
    }
    const errors = { ...(b.errors ?? {}) };
    if (a.value !== b.value && b.value) {
      errors['mismatch'] = true;
    } else {
      delete errors['mismatch'];
    }
    b.setErrors(Object.keys(errors).length ? errors : null);
    return null;
  };
}
