import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { PageResponse } from '../../dashboard/models/dashboard.model';
import { CompleteReviewRequest, ReviewHistoryItem, ReviewItem } from '../models/review.model';

@Injectable({
  providedIn: 'root',
})
export class ReviewService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/v1';

  getDueReviews(page = 0, size = 10): Observable<PageResponse<ReviewItem>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<ReviewItem>>(`${this.apiUrl}/me/reviews/due`, { params });
  }

  getUpcomingReviews(page = 0, size = 10): Observable<PageResponse<ReviewItem>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<ReviewItem>>(`${this.apiUrl}/me/reviews/upcoming`, {
      params,
    });
  }

  completeReview(problemId: number, request: CompleteReviewRequest): Observable<ReviewItem> {
    return this.http.post<ReviewItem>(`${this.apiUrl}/problems/${problemId}/review`, request);
  }

  skipReview(problemId: number): Observable<ReviewItem> {
    return this.http.post<ReviewItem>(`${this.apiUrl}/problems/${problemId}/review/skip`, {});
  }

  getReviewHistory(page = 0, size = 10): Observable<PageResponse<ReviewHistoryItem>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<ReviewHistoryItem>>(`${this.apiUrl}/me/reviews/history`, {
      params,
    });
  }
}
