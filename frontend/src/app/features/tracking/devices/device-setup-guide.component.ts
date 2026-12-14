import { Component, signal } from '@angular/core';
import { environment } from '../../../../environments/environment';

/**
 * Device setup help (PHP tracking/devices/create.blade.php side panels). The new system receives positions
 * over HTTP (JSON) at the public GPS endpoint instead of the raw TCP ports shown by the PHP page.
 */
@Component({
  selector: 'app-device-setup-guide',
  template: `
    <div class="card">
      <button type="button" class="card-header btn text-start d-flex justify-content-between align-items-center w-100" (click)="open.set(!open())" [attr.aria-expanded]="open()">
        <span><i class="bi bi-info-circle me-1"></i>Device setup guide</span>
        <i class="bi" [class]="open() ? 'bi bi-chevron-up' : 'bi bi-chevron-down'"></i>
      </button>
      @if (open()) {
        <div class="card-body">
          <div class="row g-3">
            <div class="col-md-6">
              <h6 class="fw-semibold">Teltonika GPS</h6>
              <p class="small text-muted mb-1">Supported models</p>
              <ul class="list-unstyled small">
                @for (m of teltonika; track m) {
                  <li><i class="bi bi-check text-success"></i> {{ m }}</li>
                }
              </ul>
            </div>
            <div class="col-md-6">
              <h6 class="fw-semibold">Sino Track GPS</h6>
              <p class="small text-muted mb-1">Supported models</p>
              <ul class="list-unstyled small">
                @for (m of sinoTrack; track m) {
                  <li><i class="bi bi-check text-success"></i> {{ m }}</li>
                }
              </ul>
            </div>
            <div class="col-12">
              <h6 class="fw-semibold">Server configuration</h6>
              <table class="table table-sm small mb-2">
                <tbody>
                  <tr><th class="w-25">Endpoint</th><td><code>{{ endpoint }}</code></td></tr>
                  <tr><th>Method / format</th><td>HTTP POST, JSON body (no login token needed)</td></tr>
                  <tr><th>Device identity</th><td><code>deviceId</code> (or <code>device_id</code>) = the Device ID (IMEI) saved here; the device must be Active</td></tr>
                </tbody>
              </table>
              <pre class="bg-light border rounded p-2 small mb-0"><code>{{ sample }}</code></pre>
            </div>
            <div class="col-12">
              <h6 class="fw-semibold">Setup steps</h6>
              <ol class="small mb-0">
                <li><strong>Insert SIM card</strong> - insert an active SIM card with a data plan.</li>
                <li><strong>Power on the device</strong> - wait for GPS and network connection (5-10 minutes).</li>
                <li><strong>Configure the server</strong> - point the device or its gateway to the endpoint above.</li>
                <li><strong>Add the device here</strong> - record the IMEI from the device label.</li>
                <li><strong>Assign it to a vehicle</strong> - select the vehicle for live tracking.</li>
                <li><strong>Test the connection</strong> - the device shows as "Online" in the list.</li>
                <li><strong>View on the map</strong> - open Live Tracking to see the vehicle.</li>
              </ol>
            </div>
          </div>
        </div>
      }
    </div>
  `,
})
export class DeviceSetupGuideComponent {
  protected readonly open = signal(false);
  protected readonly teltonika = ['FMB920', 'FMB910', 'FMB640', 'FMB630'];
  protected readonly sinoTrack = ['ST-906', 'ST-901', 'ST-902'];
  protected readonly endpoint = new URL(`${environment.apiUrl}/tracking/gps-data`, window.location.origin).toString();
  protected readonly sample = JSON.stringify(
    {
      deviceId: '356307042441013',
      latitude: -6.7924,
      longitude: 39.2083,
      speed: 42,
      heading: 180,
      satellites: 9,
      validFix: true,
      gpsTime: '2026-12-08T10:15:30',
      ignition: true,
      fuelLevel: 63.5,
      analogInputs: { '1': 3.42 },
    },
    null,
    2,
  );
}
