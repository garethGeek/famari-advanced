import { Component, VERSION } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { SYSTEM_SETTINGS } from '../settings.constants';

/**
 * General settings (PHP settings/general.blade.php). The PHP form posted to SettingsController@update,
 * which saved nothing, so this page shows the values the system actually uses, read-only.
 */
@Component({
  selector: 'app-general-settings',
  imports: [RouterLink, PageHeaderComponent],
  templateUrl: './general-settings.component.html',
})
export class GeneralSettingsComponent {
  protected readonly settings = SYSTEM_SETTINGS;
  protected readonly angularVersion = VERSION.full;
}
