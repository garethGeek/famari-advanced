import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NotificationService } from '../../../core/services/notification.service';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { SmsSettingsDto } from '../models/sms-settings.models';
import { SmsSettingsService } from '../services/sms-settings.service';

/**
 * Integrations overview (PHP settings/integrations.blade.php). The PHP on/off switches and "Configure"
 * buttons for GPS, email, payment and accounting did nothing; here each card states how the integration
 * actually works in this system and links to the screen that manages it.
 */
@Component({
  selector: 'app-integrations',
  imports: [RouterLink, PageHeaderComponent],
  templateUrl: './integrations.component.html',
})
export class IntegrationsComponent implements OnInit {
  private readonly smsSettings = inject(SmsSettingsService);
  private readonly notify = inject(NotificationService);

  protected readonly sms = signal<SmsSettingsDto | null>(null);
  protected readonly smsLoading = signal(true);
  protected readonly enabledCount = computed(() => Object.values(this.sms()?.notifications ?? {}).filter((v) => v).length);
  protected readonly totalCount = computed(() => Object.keys(this.sms()?.notifications ?? {}).length);

  ngOnInit(): void {
    this.smsSettings.get().subscribe({
      next: (s) => {
        this.sms.set(s);
        this.smsLoading.set(false);
      },
      error: (err) => {
        this.smsLoading.set(false);
        this.notify.httpError(err, 'Could not load the SMS settings.');
      },
    });
  }
}
