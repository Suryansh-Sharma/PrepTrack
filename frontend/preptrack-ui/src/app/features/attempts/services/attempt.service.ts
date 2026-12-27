import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { PageResponse } from '../../dashboard/models/dashboard.model';
import {
  AttemptResponse,
  CreateAttemptRequest,
  UpdateAttemptRequest,
} from '../models/attempt.model';

@Injectable({
  providedIn: 'root',
})
export class AttemptService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/v1/attempts';

  createAttempt(request: CreateAttemptRequest): Observable<string> {
    return this.http.post(this.apiUrl, request, { responseType: 'text' });
  }

  updateAttempt(request: UpdateAttemptRequest): Observable<void> {
    return this.http.put<void>(this.apiUrl, request);
  }

  deleteAttempt(attemptId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${attemptId}`);
  }

  getAttemptById(id: number): Observable<AttemptResponse> {
    return this.http.get<AttemptResponse>(`${this.apiUrl}/${id}`);
  }

  getUserAttempts(page = 0, size = 10): Observable<PageResponse<AttemptResponse>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<AttemptResponse>>(this.apiUrl, { params });
  }

  getAttemptsByProblem(
    problemId: number,
    page = 0,
    size = 10,
  ): Observable<PageResponse<AttemptResponse>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<AttemptResponse>>(`${this.apiUrl}/problems/${problemId}`, {
      params,
    });
  }
}
