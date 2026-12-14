import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-auth-layout',
  imports: [RouterOutlet],
  template: `
    <div class="auth-page d-flex align-items-center justify-content-center p-3">
      <div class="auth-card card shadow-sm w-100">
        <div class="card-body p-4 p-md-5">
          <div class="text-center mb-4">
            <i class="bi bi-truck-front-fill fs-1 text-primary"></i>
            <h1 class="h4 mt-2 mb-0">{{ appName }}</h1>
            <p class="text-muted small mb-0">Fleet &amp; Logistics Management</p>
          </div>
          <router-outlet />
        </div>
      </div>
    </div>
  `,
  styles: `
    .auth-page {
      min-height: 100vh;
      background: linear-gradient(135deg, var(--famari-sidebar-bg) 0%, #1f3a5f 100%);
    }
    .auth-card {
      max-width: 440px;
      border: 0;
    }
  `,
})
export class AuthLayoutComponent {
  protected readonly appName = environment.appName;
}
