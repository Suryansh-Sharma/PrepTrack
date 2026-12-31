import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, forkJoin } from 'rxjs';
import { AttemptResponse } from '../../../attempts/models/attempt.model';
import { AttemptService } from '../../../attempts/services/attempt.service';
import {
  DashboardProgressResponse,
  ProgressPeriod,
  TopicData,
} from '../../../dashboard/models/dashboard.model';
import { DashboardService } from '../../../dashboard/services/dashboard.service';
import { ReviewHistoryItem } from '../../../reviews/models/review.model';
import { ReviewService } from '../../../reviews/services/review.service';
import { ErrorAlertComponent } from '../../../../shared/components/error-alert/error-alert.component';

@Component({
  selector: 'pt-analytics',
  imports: [DatePipe, DecimalPipe, ErrorAlertComponent],
  templateUrl: './analytics.html',
  styleUrl: './analytics.css',
})
export class Analytics implements OnInit {
  private readonly dashboardService = inject(DashboardService);
  private readonly attemptService = inject(AttemptService);
  private readonly reviewService = inject(ReviewService);
  private readonly destroyRef = inject(DestroyRef);

  selectedPeriod = signal<ProgressPeriod>('THIRTY_DAYS');
  progress = signal<DashboardProgressResponse | null>(null);
  topics = signal<TopicData[]>([]);
  attempts = signal<AttemptResponse[]>([]);
  reviewHistory = signal<ReviewHistoryItem[]>([]);
  isLoading = signal<boolean>(true);
  error = signal<string | null>(null);

  maxDailyTotal = computed(() => {
    const data = this.progress()?.data ?? [];
    const max = Math.max(...data.map((d) => d.attempts + d.reviews), 0);
    return max > 0 ? max : 1;
  });

  weakestTopicsFirst = computed(() =>
    [...this.topics()].sort((a, b) => a.accuracy - b.accuracy),
  );

  ngOnInit() {
    this.loadAnalytics();
  }

  loadAnalytics() {
    this.isLoading.set(true);
    this.error.set(null);
    forkJoin({
      progress: this.dashboardService.getProgress(this.selectedPeriod()),
      topics: this.dashboardService.getTopicProgress(),
      attempts: this.attemptService.getUserAttempts(0, 10),
      reviewHistory: this.reviewService.getReviewHistory(0, 10),
    })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.isLoading.set(false)),
      )
      .subscribe({
        next: (res) => {
          this.progress.set(res.progress);
          this.topics.set(res.topics.topics);
          this.attempts.set(res.attempts.content);
          this.reviewHistory.set(res.reviewHistory.content);
        },
        error: () => {
          this.error.set('Failed to load analytics !!');
        },
      });
  }

  onPeriodChange(period: ProgressPeriod) {
    if (period === this.selectedPeriod()) {
      return;
    }
    this.selectedPeriod.set(period);
    this.dashboardService
      .getProgress(period)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (res) => {
          this.progress.set(res);
        },
      });
  }
}
