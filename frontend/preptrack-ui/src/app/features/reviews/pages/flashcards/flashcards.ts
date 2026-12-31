import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, forkJoin } from 'rxjs';
import { ToastService } from '../../../../core/services/toast.service';
import { ReviewItem } from '../../models/review.model';
import { ReviewService } from '../../services/review.service';
import { ErrorAlertComponent } from '../../../../shared/components/error-alert/error-alert.component';

@Component({
  selector: 'pt-flashcards',
  imports: [DatePipe, DecimalPipe, ErrorAlertComponent],
  templateUrl: './flashcards.html',
  styleUrl: './flashcards.css',
})
export class Flashcards implements OnInit {
  // 1. Injected dependencies
  private readonly reviewService = inject(ReviewService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  // 2. Public state (signals & computed)
  dueReviews = signal<ReviewItem[]>([]);
  upcomingReviews = signal<ReviewItem[]>([]);
  currentIndex = signal<number>(0);
  isRevealed = signal<boolean>(false);
  isLoading = signal<boolean>(true);
  isSubmitting = signal<boolean>(false);
  error = signal<string | null>(null);

  currentCard = computed(() => this.dueReviews()[this.currentIndex()] ?? null);
  remainingCount = computed(() => Math.max(0, this.dueReviews().length - this.currentIndex()));

  // 3. Lifecycle hooks
  ngOnInit(): void {
    this.loadReviews();
  }

  // 4. Public methods
  loadReviews(): void {
    this.isLoading.set(true);
    this.error.set(null);
    this.currentIndex.set(0);
    this.isRevealed.set(false);

    forkJoin({
      due: this.reviewService.getDueReviews(),
      upcoming: this.reviewService.getUpcomingReviews(),
    })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.isLoading.set(false)),
      )
      .subscribe({
        next: (res) => {
          this.dueReviews.set(res.due.content);
          this.upcomingReviews.set(res.upcoming.content);
        },
        error: (err) => {
          this.error.set('Failed to load reviews.');
          console.error(err);
        },
      });
  }

  revealCard(): void {
    this.isRevealed.set(true);
  }

  rateCard(confidence: number): void {
    const card = this.currentCard();
    if (!card || this.isSubmitting()) {
      return;
    }

    this.isSubmitting.set(true);
    this.reviewService
      .completeReview(card.problemId, { confidence })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.isSubmitting.set(false)),
      )
      .subscribe({
        next: () => {
          this.toastService.success('Review recorded');
          this.advanceQueue();
        },
        error: () => this.toastService.error('Failed to submit review'),
      });
  }

  skipCard(): void {
    const card = this.currentCard();
    if (!card || this.isSubmitting()) {
      return;
    }

    this.isSubmitting.set(true);
    this.reviewService
      .skipReview(card.problemId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.isSubmitting.set(false)),
      )
      .subscribe({
        next: () => {
          this.toastService.success('Review skipped');
          this.advanceQueue();
        },
        error: () => this.toastService.error('Failed to skip review'),
      });
  }

  // 5. Private helpers
  private advanceQueue(): void {
    this.isRevealed.set(false);
    this.currentIndex.update((i) => i + 1);
  }
}
