import { AfterViewInit, Component, ElementRef, OnDestroy, effect, input, viewChild } from '@angular/core';
import { Chart, ChartData, ChartOptions, ChartType, registerables } from 'chart.js';

Chart.register(...registerables);

/**
 * Chart.js canvas.
 *   <app-chart type="bar" [data]="{ labels: months, datasets: [{ label: 'Revenue', data: values }] }" height="300px" />
 */
@Component({
  selector: 'app-chart',
  template: `<div [style.height]="height()" class="position-relative"><canvas #canvas></canvas></div>`,
})
export class ChartComponent implements AfterViewInit, OnDestroy {
  readonly type = input<ChartType>('bar');
  readonly data = input.required<ChartData>();
  readonly options = input<ChartOptions>({});
  readonly height = input('300px');

  private readonly canvas = viewChild.required<ElementRef<HTMLCanvasElement>>('canvas');
  private chart?: Chart;

  constructor() {
    effect(() => {
      const data = this.data();
      const options = this.options();
      if (this.chart) {
        this.chart.data = data;
        this.chart.options = { responsive: true, maintainAspectRatio: false, ...options };
        this.chart.update();
      }
    });
  }

  ngAfterViewInit(): void {
    this.chart = new Chart(this.canvas().nativeElement, {
      type: this.type(),
      data: this.data(),
      options: { responsive: true, maintainAspectRatio: false, ...this.options() },
    });
  }

  ngOnDestroy(): void {
    this.chart?.destroy();
  }
}
