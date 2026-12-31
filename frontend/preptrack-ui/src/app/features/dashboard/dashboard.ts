import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { finalize, forkJoin } from 'rxjs';
import { PageResponse } from '../../shared/models/commonTypes';
import { AuthService } from '../auth/services/auth.service';
import {
  DashboardActivityItem,
  DashboardProgressResponse,
  DashboardResponse,
  ProgressPeriod,
  TopicProgressResponse,
} from './models/dashboard.model';
import { DashboardService } from './services/dashboard.service';
import { ErrorAlertComponent } from '../../shared/components/error-alert/error-alert.component';

@Component({
  selector: 'pt-dashboard',
  imports: [DatePipe, DecimalPipe, ErrorAlertComponent],
  templateUrl: './dashboard.html',
})
export class DashboardPage implements OnInit {
  private authService = inject(AuthService);
  private router = inject(Router);
  private dashBoardService = inject(DashboardService);
  private destroyRef = inject(DestroyRef);

  dashboard = signal<DashboardResponse | null>(null);
  progress = signal<DashboardProgressResponse | null>(null);
  topics = signal<TopicProgressResponse | null>(null);
  activity = signal<PageResponse<DashboardActivityItem> | null>(null);
  selectedPeriod = signal<ProgressPeriod>('THIRTY_DAYS');
  isLoading = signal<boolean>(false);
  error = signal<string | null>(null);

  periodTotals = computed(() => {
    const data = this.progress()?.data ?? [];
    return data.reduce(
      (acc, item) => ({
        solved: acc.solved + item.solved,
        attempts: acc.attempts + item.attempts,
        reviews: acc.reviews + item.reviews,
      }),
      { solved: 0, attempts: 0, reviews: 0 },
    );
  });

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard() {
    this.isLoading.set(true);
    this.error.set(null);

    forkJoin({
      dashboard: this.dashBoardService.getDashboard(),
      progress: this.dashBoardService.getProgress(this.selectedPeriod()),
      topics: this.dashBoardService.getTopicProgress(),
      activity: this.dashBoardService.getActivityTimeline(0, 10),
    })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => {
          this.isLoading.set(false);
        }),
      )
      .subscribe({
        next: (res) => {
          this.dashboard.set(res.dashboard);
          this.progress.set(res.progress);
          this.topics.set(res.topics);
          this.activity.set(res.activity);
        },
        error: (error) => {
          this.error.set('Failed to load dashboard data.');
          console.log(error);
        },
      });
  }

  onPeriodChange(period: ProgressPeriod) {
    if (period === this.selectedPeriod()) {
      return;
    }
    this.selectedPeriod.set(period);
    this.dashBoardService
      .getProgress(period)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (res) => {
          this.progress.set(res);
        },
        error: (error) => {
          this.error.set('Failed to update progress ');
          console.log(error);
        },
      });
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
