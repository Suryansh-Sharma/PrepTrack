import { Component, computed, DestroyRef, inject, input, OnInit, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ToastService } from '../../../../core/services/toast.service';
import {
  AttemptResponse,
  AttemptResult,
  CreateAttemptRequest,
  UpdateAttemptRequest,
} from '../../models/attempt.model';
import { AttemptService } from '../../services/attempt.service';
import { ErrorAlertComponent } from '../../../../shared/components/error-alert/error-alert.component';

@Component({
  selector: 'pt-log-attempt-modal',
  imports: [ReactiveFormsModule, ErrorAlertComponent],
  templateUrl: './log-attempt-modal.html',
  styleUrl: './log-attempt-modal.css',
})
export class LogAttemptModal implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly attemptService = inject(AttemptService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  problemId = input.required<number>();
  problemTitle = input<string>('');
  attempt = input<AttemptResponse | null>(null);
  closed = output<void>();
  saved = output<void>();

  isEditMode = computed(() => this.attempt() !== null);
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

  ngOnInit(): void {
    const existing = this.attempt();
    if (!existing) {
      return;
    }

    this.attemptForm.patchValue({
      result: existing.result,
      timeTakenMinutes: existing.timeTakenMinutes,
      confidence: existing.confidence,
      assistanceLevel: existing.assistanceLevel,
      language: existing.language,
      approachNotes: existing.approachNotes ?? '',
      solutionCode: existing.solutionCode ?? '',
    });
  }

  onSubmit() {
    if (this.attemptForm.invalid || this.isSubmitting()) {
      this.attemptForm.markAllAsTouched();
      return;
    }
    this.isSubmitting.set(true);
    this.apiError.set(null);

    const existing = this.attempt();
    if (existing) {
      const updatePayload: UpdateAttemptRequest = {
        ...this.attemptForm.getRawValue(),
        attemptId: existing.id,
        attemptedOn: existing.attemptedOn,
      };

      this.attemptService
        .updateAttempt(updatePayload)
        .pipe(
          takeUntilDestroyed(this.destroyRef),
          finalize(() => this.isSubmitting.set(false)),
        )
        .subscribe({
          next: () => {
            this.toastService.success('Attempt updated!');
            this.saved.emit();
          },
          error: (err) => {
            this.apiError.set(err.error?.message || 'Failed to update attempt');
          },
        });
      return;
    }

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
