import { Component } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { environment } from '../../../../environments/environment';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { DOC_GROUPS, DOC_SECTIONS } from '../doc-sections';

/** Documentation home (PHP documentation/index.blade.php). */
@Component({
  selector: 'app-documentation-index',
  imports: [DatePipe, RouterLink, PageHeaderComponent],
  templateUrl: './documentation-index.component.html',
})
export class DocumentationIndexComponent {
  protected readonly groups = DOC_GROUPS.map((g) => ({ ...g, sections: DOC_SECTIONS.filter((s) => s.group === g.key) }));
  protected readonly today = new Date();
  protected readonly environmentName = environment.production ? 'Production' : 'Development';

  protected readonly quickStart = [
    { step: '1. Set up the fleet', text: 'Add your vehicles and drivers to start managing fleet operations.', icon: 'truck', color: 'primary', section: 'fleet' },
    { step: '2. Add customers', text: 'Register your customers and record their transport orders.', icon: 'person-plus', color: 'success', section: 'customers' },
    { step: '3. Create trips', text: 'Schedule trips with a vehicle, a driver and a customer.', icon: 'signpost-split', color: 'warning', section: 'trips' },
    { step: '4. View reports', text: 'Follow business performance with the fleet, financial and operational reports.', icon: 'bar-chart', color: 'info', section: 'reports' },
  ];
}
