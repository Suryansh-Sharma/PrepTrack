import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { PageResponse } from '../../dashboard/models/dashboard.model';
import {
  AddToUserRequest,
  ProblemFilter,
  UpdateUserProblemRequest,
  UserProblemResponse,
} from '../models/problem-model';

@Injectable({
  providedIn: 'root',
})
export class UserProblemService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/v1/me/problems';

  getUserProblems(filter: ProblemFilter = {}): Observable<PageResponse<UserProblemResponse>> {
    let params = new HttpParams();
    if (filter.search) params = params.set('search', filter.search);
    if (filter.topic) params = params.set('topic', filter.topic);
    if (filter.difficulty) params = params.set('difficulty', filter.difficulty);
    if (filter.sortBy) params = params.set('sortBy', filter.sortBy);
    if (filter.sortDirection) params = params.set('sortDirection', filter.sortDirection);
    if (filter.page !== undefined) params = params.set('page', filter.page);
    if (filter.size !== undefined) params = params.set('size', filter.size);

    return this.http.get<PageResponse<UserProblemResponse>>(this.apiUrl, { params });
  }

  addToUser(request: AddToUserRequest): Observable<string> {
    return this.http.post(this.apiUrl, request, { responseType: 'text' });
  }

  updateUserProblem(request: UpdateUserProblemRequest): Observable<void> {
    return this.http.put<void>(this.apiUrl, request);
  }

  removeUserProblem(problemId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${problemId}`);
  }
}
