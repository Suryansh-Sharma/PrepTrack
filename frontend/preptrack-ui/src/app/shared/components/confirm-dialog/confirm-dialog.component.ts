import { Component, input, output } from '@angular/core';

@Component({
  selector: 'pt-confirm-dialog',
  standalone: true,
  template: `
    <div
      class="modal-backdrop"
      (click)="onCancel()"
      style="
        position: fixed;
        inset: 0;
        background-color: rgba(9, 13, 22, 0.75);
        backdrop-filter: blur(8px);
        -webkit-backdrop-filter: blur(8px);
        z-index: 1100;
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 1rem;
      "
    >
      <div
        role="dialog"
        aria-modal="true"
        class="card"
        (click)="$event.stopPropagation()"
        style="
          width: 100%;
          max-width: 420px;
          padding: 1.5rem;
          border: 1px solid var(--border-active);
          background-color: var(--bg-surface);
          box-shadow: var(--shadow-lg);
        "
      >
        <h2 class="text-lg font-bold mb-2" style="color: var(--text-primary)">
          {{ title() }}
        </h2>
        <p class="text-sm mb-6" style="color: var(--text-secondary)">
          {{ message() }}
        </p>

        <div class="flex justify-end gap-3">
          <button
            type="button"
            class="btn btn-ghost"
            [disabled]="isLoading()"
            (click)="onCancel()"
          >
            {{ cancelLabel() }}
          </button>
          <button
            type="button"
            class="btn"
            [class.btn-primary]="!danger()"
            [disabled]="isLoading()"
            [style]="
              danger()
                ? 'background: var(--color-danger); color: #ffffff; border-color: var(--color-danger)'
                : ''
            "
            (click)="confirmed.emit()"
          >
            {{ isLoading() ? 'Working...' : confirmLabel() }}
          </button>
        </div>
      </div>
    </div>
  `,
})
export class ConfirmDialogComponent {
  title = input<string>('Confirm action');
  message = input.required<string>();
  confirmLabel = input<string>('Confirm');
  cancelLabel = input<string>('Cancel');
  danger = input<boolean>(true);
  isLoading = input<boolean>(false);

  confirmed = output<void>();
  cancelled = output<void>();

  onCancel(): void {
    if (this.isLoading()) {
      return;
    }
    this.cancelled.emit();
  }
}
