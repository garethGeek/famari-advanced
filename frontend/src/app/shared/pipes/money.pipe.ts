import { Pipe, PipeTransform } from '@angular/core';

/** 1234567.5 -> "TZS 1,234,567.50". Pass a currency code to override TZS; pass '' for no prefix. */
@Pipe({ name: 'money' })
export class MoneyPipe implements PipeTransform {
  transform(value: number | string | null | undefined, currency = 'TZS', decimals = 2): string {
    const n = value === null || value === undefined || value === '' ? 0 : Number(value);
    const text = (Number.isFinite(n) ? n : 0).toLocaleString('en-US', {
      minimumFractionDigits: decimals,
      maximumFractionDigits: decimals,
    });
    return currency ? `${currency} ${text}` : text;
  }
}
