import { Component, input, output } from '@angular/core';

@Component({
  selector: 'pt-error-alert',
  standalone: true,
  template: `
    <div
      role="alert"
      class="p-4 rounded-xl flex items-center justify-between gap-4"
      style="
        background: var(--bg-danger-dim);
        color: var(--color-danger);
        border: 1px solid var(--border-danger-dim);
      "
    >
      <p class="text-sm m-0" style="color: var(--color-danger)">{{ message() }}</p>
      @if (showRetry()) {
        <button
          type="button"
          (click)="retry.emit()"
          class="btn btn-primary shrink-0"
          style="padding: 0.375rem 0.75rem; font-size: 0.75rem"
        >
          {{ retryLabel() }}
        </button>
      }
    </div>
  `,
})
export class ErrorAlertComponent {
  message = input.required<string>();
  showRetry = input<boolean>(false);
  retryLabel = input<string>('Retry');
  retry = output<void>();
}
