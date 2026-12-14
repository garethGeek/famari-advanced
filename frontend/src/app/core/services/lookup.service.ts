import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ListResponse, Lookup } from '../models/api.models';
import { toHttpParams } from '../utils/http-params';

/**
 * Dropdown data ({id, name, code}) from every module's GET .../lookup endpoint.
 * Each owning module implements its endpoint; screens anywhere use these methods.
 * Optional filters are passed as query parameters (e.g. vehicles({ status: 'AVAILABLE' })).
 */
@Injectable({ providedIn: 'root' })
export class LookupService {
  private readonly http = inject(HttpClient);

  users(params?: object): Observable<Lookup[]> { return this.get('/users/lookup', params); }
  vehicles(params?: object): Observable<Lookup[]> { return this.get('/fleet/vehicles/lookup', params); }
  drivers(params?: object): Observable<Lookup[]> { return this.get('/fleet/drivers/lookup', params); }
  fuelStations(params?: object): Observable<Lookup[]> { return this.get('/fuel/stations/lookup', params); }
  customers(params?: object): Observable<Lookup[]> { return this.get('/customers/lookup', params); }
  employees(params?: object): Observable<Lookup[]> { return this.get('/hr/employees/lookup', params); }
  inventoryItems(params?: object): Observable<Lookup[]> { return this.get('/inventory/items/lookup', params); }
  suppliers(params?: object): Observable<Lookup[]> { return this.get('/inventory/suppliers/lookup', params); }
  trackingDevices(params?: object): Observable<Lookup[]> { return this.get('/tracking/devices/lookup', params); }
  spareParts(params?: object): Observable<Lookup[]> { return this.get('/workshop/spare-parts/lookup', params); }
  maintenanceRequests(params?: object): Observable<Lookup[]> { return this.get('/workshop/maintenance-requests/lookup', params); }
  jobCards(params?: object): Observable<Lookup[]> { return this.get('/workshop/job-cards/lookup', params); }
  accounts(params?: object): Observable<Lookup[]> { return this.get('/accounting/accounts/lookup', params); }
  bankAccounts(params?: object): Observable<Lookup[]> { return this.get('/accounting/bank-accounts/lookup', params); }
  currencies(params?: object): Observable<Lookup[]> { return this.get('/accounting/currencies/lookup', params); }
  taxes(params?: object): Observable<Lookup[]> { return this.get('/accounting/taxes/lookup', params); }

  private get(path: string, params?: object): Observable<Lookup[]> {
    return this.http
      .get<ListResponse<Lookup>>(`${environment.apiUrl}${path}`, { params: toHttpParams(params) })
      .pipe(map((r) => r.data ?? []));
  }
}
