import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { ToastService } from '../../../../core/services/toast.service';
import { ConfirmDialogComponent } from '../../../../shared/components/confirm-dialog/confirm-dialog.component';
import { ErrorAlertComponent } from '../../../../shared/components/error-alert/error-alert.component';
import { LogAttemptModal } from '../../components/log-attempt-modal/log-attempt-modal';
import { AttemptResponse } from '../../models/attempt.model';
import { AttemptService } from '../../services/attempt.service';

@Component({
  selector: 'pt-problem-attempts',
  imports: [DatePipe, RouterLink, LogAttemptModal, ErrorAlertComponent, ConfirmDialogComponent],
  templateUrl: './problem-attempts.html',
  styleUrl: './problem-attempts.css',
})
export class ProblemAttempts implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly attemptService = inject(AttemptService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  problemId = signal<number>(0);
  attempts = signal<AttemptResponse[]>([]);
  isLoading = signal<boolean>(true);
  deletingId = signal<number | null>(null);
  pendingDeleteId = signal<number | null>(null);
  isLogModalOpen = signal<boolean>(false);
  editingAttempt = signal<AttemptResponse | null>(null);
  error = signal<string | null>(null);

  ngOnInit(): void {
    const rawId = this.route.snapshot.paramMap.get('id');
    const id = Number(rawId);
    if (!rawId || Number.isNaN(id) || id <= 0) {
      this.error.set('Invalid problem ID.');
      this.isLoading.set(false);
      return;
    }

    this.problemId.set(id);
    this.loadAttempts();
  }

  loadAttempts(): void {
    this.isLoading.set(true);
    this.error.set(null);

    this.attemptService
      .getAttemptsByProblem(this.problemId(), 0, 20)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.isLoading.set(false)),
      )
      .subscribe({
        next: (data) => this.attempts.set(data.content),
        error: () => this.error.set('Failed to load attempts.'),
      });
  }

  requestDelete(attemptId: number): void {
    if (this.deletingId() !== null) {
      return;
    }
    this.pendingDeleteId.set(attemptId);
  }

  cancelDelete(): void {
    this.pendingDeleteId.set(null);
  }

  confirmDelete(): void {
    const attemptId = this.pendingDeleteId();
    if (attemptId === null || this.deletingId() !== null) {
      return;
    }

    this.deletingId.set(attemptId);
    this.attemptService
      .deleteAttempt(attemptId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.deletingId.set(null)),
      )
      .subscribe({
        next: () => {
          this.pendingDeleteId.set(null);
          this.attempts.update((list) => list.filter((a) => a.id !== attemptId));
          this.toastService.success('Attempt deleted');
        },
        error: () => this.toastService.error('Failed to delete attempt'),
      });
  }

  openEditModal(attempt: AttemptResponse): void {
    this.editingAttempt.set(attempt);
    this.isLogModalOpen.set(true);
  }

  closeAttemptModal(): void {
    this.isLogModalOpen.set(false);
    this.editingAttempt.set(null);
  }

  onAttemptSaved(): void {
    this.closeAttemptModal();
    this.loadAttempts();
  }
}
