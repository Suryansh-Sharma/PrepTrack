import { DatePipe, TitleCasePipe } from '@angular/common';
import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { ToastService } from '../../../../core/services/toast.service';
import { SpinnerComponent } from '../../../../shared/components/spinner/spinner.component';
import { UserProblemResponse } from '../../models/problem-model';
import { UserProblemService } from '../../services/user-problem.service';

@Component({
  selector: 'pt-my-problems',
  imports: [DatePipe, TitleCasePipe, RouterLink, SpinnerComponent],
  templateUrl: './my-problems.html',
  styleUrl: './my-problems.css',
})
export class MyProblems implements OnInit {
  private readonly userProblemService = inject(UserProblemService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  problems = signal<UserProblemResponse[]>([]);
  showArchived = signal<boolean>(false);
  isLoading = signal<boolean>(true);
  updatingId = signal<number | null>(null);
  error = signal<string | null>(null);

  visibleProblems = computed(() =>
    this.problems().filter((p) => (this.showArchived() ? true : !p.isArchived)),
  );

  ngOnInit(): void {
    this.loadUserProblems();
  }

  loadUserProblems(): void {
    this.isLoading.set(true);
    this.error.set(null);

    this.userProblemService
      .getUserProblems({ page: 0, size: 50 })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.isLoading.set(false)),
      )
      .subscribe({
        next: (res) => this.problems.set(res.content),
        error: () => this.error.set('Failed to load your problems.'),
      });
  }

  toggleArchivedFilter(): void {
    this.showArchived.update((v) => !v);
  }

  toggleArchive(item: UserProblemResponse): void {
    if (this.updatingId() !== null) {
      return;
    }

    const nextArchived = !item.isArchived;
    this.updatingId.set(item.problem.id);

    this.userProblemService
      .updateUserProblem({
        problemId: item.problem.id,
        isArchived: nextArchived,
        note: item.personalNotes ?? '',
      })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.updatingId.set(null)),
      )
      .subscribe({
        next: () => {
          this.problems.update((list) =>
            list.map((p) =>
              p.problem.id === item.problem.id ? { ...p, isArchived: nextArchived } : p,
            ),
          );
          this.toastService.success(nextArchived ? 'Problem archived' : 'Problem unarchive');
        },
        error: () => this.toastService.error('Failed to update problem'),
      });
  }

  removeProblem(problemId: number): void {
    if (this.updatingId() !== null) {
      return;
    }

    this.updatingId.set(problemId);
    this.userProblemService
      .removeUserProblem(problemId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.updatingId.set(null)),
      )
      .subscribe({
        next: () => {
          this.problems.update((list) => list.filter((p) => p.problem.id !== problemId));
          this.toastService.success('Removed from My Problems');
        },
        error: () => this.toastService.error('Failed to remove problem'),
      });
  }
}
