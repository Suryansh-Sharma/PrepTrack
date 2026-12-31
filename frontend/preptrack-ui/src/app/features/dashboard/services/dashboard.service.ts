import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { PageResponse } from '../../../shared/models/commonTypes';
import {
  DashboardActivityItem,
  DashboardProgressResponse,
  DashboardResponse,
  ProgressPeriod,
  TopicProgressResponse,
} from '../models/dashboard.model';

@Injectable({
  providedIn: 'root',
})
export class DashboardService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/v1/me/dashboard';

  getDashboard(): Observable<DashboardResponse> {
    return this.http.get<DashboardResponse>(this.apiUrl);
  }

  getProgress(period: ProgressPeriod = 'THIRTY_DAYS'): Observable<DashboardProgressResponse> {
    const params = new HttpParams().set('period', period);
    return this.http.get<DashboardProgressResponse>(`${this.apiUrl}/progress`, { params });
  }

  getTopicProgress(): Observable<TopicProgressResponse> {
    return this.http.get<TopicProgressResponse>(`${this.apiUrl}/topics`);
  }

  getActivityTimeline(
    page = 0,
    size = 10,
  ): Observable<PageResponse<DashboardActivityItem>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<DashboardActivityItem>>(`${this.apiUrl}/activity`, {
      params,
    });
  }
}
