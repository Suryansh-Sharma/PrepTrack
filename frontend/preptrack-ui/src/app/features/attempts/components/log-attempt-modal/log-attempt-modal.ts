import { Component, DestroyRef, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ToastService } from '../../../../core/services/toast.service';
import { AttemptResult, CreateAttemptRequest } from '../../models/attempt.model';
import { AttemptService } from '../../services/attempt.service';
import { ErrorAlertComponent } from '../../../../shared/components/error-alert/error-alert.component';

@Component({
  selector: 'pt-log-attempt-modal',
  imports: [ReactiveFormsModule, ErrorAlertComponent],
  templateUrl: './log-attempt-modal.html',
  styleUrl: './log-attempt-modal.css',
})
export class LogAttemptModal {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly attemptService = inject(AttemptService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  problemId = input.required<number>();
  problemTitle = input<string>('');
  closed = output<void>();
  saved = output<void>();

  isSubmitting = signal<boolean>(false);
  apiError = signal<string | null>(null);

  attemptForm = this.fb.group({
    result: ['SOLVED' as AttemptResult, [Validators.required]],
    timeTakenMinutes: [30, [Validators.required, Validators.min(0)]],
    confidence: [4, [Validators.required, Validators.min(1), Validators.max(5)]],
    assistanceLevel: ['None', [Validators.required, Validators.maxLength(50)]],
    language: ['Java', [Validators.required, Validators.maxLength(50)]],
    approachNotes: ['', [Validators.maxLength(2000)]],
    solutionCode: ['', [Validators.maxLength(10000)]],
  });

  onSubmit() {
    if (this.attemptForm.invalid || this.isSubmitting()) {
      this.attemptForm.markAllAsTouched();
      return;
    }
    this.isSubmitting.set(true);
    this.apiError.set(null);

    const payload: CreateAttemptRequest = {
      ...this.attemptForm.getRawValue(),
      problemId: this.problemId(),
      attemptedOn: new Date().toISOString(),
    };

    this.attemptService
      .createAttempt(payload)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.isSubmitting.set(false)),
      )
      .subscribe({
        next: () => {
          this.toastService.success('Attempt logged!');
          this.saved.emit();
        },
        error: (err) => {
          this.apiError.set(err.error?.message || 'Failed to log attempt');
        },
      });
  }

  onClose() {
    this.closed.emit();
  }
}
