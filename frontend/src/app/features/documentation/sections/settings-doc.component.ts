import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/** Documentation: System Settings (adapted from PHP documentation/sections/settings.blade.php). */
@Component({
  selector: 'app-settings-doc',
  imports: [RouterLink],
  templateUrl: './settings-doc.component.html',
})
export class SettingsDocComponent {}
