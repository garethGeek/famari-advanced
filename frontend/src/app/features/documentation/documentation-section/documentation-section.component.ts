import { Component, Type, computed, effect, input, signal } from '@angular/core';
import { NgComponentOutlet } from '@angular/common';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { DOC_SECTIONS, findDocSection } from '../doc-sections';

/** One documentation section with the section menu (PHP documentation/section.blade.php). Unknown keys show "not found". */
@Component({
  selector: 'app-documentation-section',
  imports: [NgComponentOutlet, RouterLink, RouterLinkActive, PageHeaderComponent, LoadingComponent, EmptyStateComponent],
  template: `
    <app-page-header [title]="current()?.title ?? 'Documentation'" [breadcrumbs]="[{ label: 'Documentation', link: '/documentation' }, { label: current()?.title ?? 'Not found' }]" />
    <div class="row g-3">
      <div class="col-lg-3">
        <div class="card">
          <div class="card-header">Documentation Sections</div>
          <nav class="list-group list-group-flush" aria-label="Documentation sections">
            @for (s of sections; track s.key) {
              <a [routerLink]="['/documentation', s.key]" routerLinkActive="active" class="list-group-item list-group-item-action small">
                <i class="bi me-2" [class]="'bi me-2 bi-' + s.icon"></i>{{ s.title }}
              </a>
            }
          </nav>
        </div>
      </div>
      <div class="col-lg-9">
        <div class="card">
          <div class="card-header">{{ current()?.title ?? 'Section not found' }}</div>
          <div class="card-body doc-content">
            @if (!current()) {
              <app-empty-state message="This documentation section does not exist." icon="question-circle">
                <a routerLink="/documentation" class="btn btn-sm btn-primary">All sections</a>
              </app-empty-state>
            } @else if (component(); as c) {
              <ng-container *ngComponentOutlet="c" />
            } @else {
              <app-loading />
            }
          </div>
        </div>
      </div>
    </div>
  `,
  styles: `
    :host ::ng-deep .doc-content h2 { font-size: 1.35rem; }
    :host ::ng-deep .doc-content h3 { font-size: 1.1rem; margin-top: 1.5rem; }
    :host ::ng-deep .doc-content h4 { font-size: 1rem; }
  `,
})
export class DocumentationSectionComponent {
  /** Route parameter. */
  readonly section = input.required<string>();

  protected readonly sections = DOC_SECTIONS;
  protected readonly current = computed(() => findDocSection(this.section()));
  protected readonly component = signal<Type<unknown> | null>(null);

  constructor() {
    effect(() => {
      const section = this.current();
      this.component.set(null);
      if (!section) {
        return;
      }
      section.load().then((c) => {
        if (this.current() === section) {
          this.component.set(c);
        }
      });
    });
  }
}
