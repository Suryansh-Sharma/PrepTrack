import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { PageResponse } from '../../../shared/models/commonTypes';
import {
  CreateBulkProblem as CreateProblemBulk,
  CreateOrUpdateProblem,
  ProblemFilter,
  ProblemResponse,
} from '../models/problem-model';

@Injectable({
  providedIn: 'root',
})
export class ProblemService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/v1/problems';

  getProblemById(id: number): Observable<ProblemResponse> {
    return this.http.get<ProblemResponse>(`${this.apiUrl}/${id}`);
  }

  updateProblem(id: number, request: CreateOrUpdateProblem): Observable<string> {
    return this.http.put(`${this.apiUrl}/${id}`, request, { responseType: 'text' });
  }

  deleteProblem(id: number): Observable<string> {
    return this.http.delete(`${this.apiUrl}/${id}`, { responseType: 'text' });
  }

  getProblems(filter: ProblemFilter = {}): Observable<PageResponse<ProblemResponse>> {
    let params = new HttpParams();

    if (filter.search) {
      params = params.set('search', filter.search);
    }

    if (filter.topic) {
      params = params.set('topic', filter.topic);
    }

    if (filter.difficulty) {
      params = params.set('difficulty', filter.difficulty);
    }

    if (filter.sortBy) {
      params = params.set('sortBy', filter.sortBy);
    }

    if (filter.sortDirection) {
      params = params.set('sortDirection', filter.sortDirection);
    }

    if (filter.page !== undefined) {
      params = params.set('page', filter.page);
    }

    if (filter.size !== undefined) {
      params = params.set('size', filter.size);
    }

    return this.http.get<PageResponse<ProblemResponse>>(this.apiUrl, { params });
  }

  createProblem(request: CreateOrUpdateProblem): Observable<string> {
    return this.http.post(`${this.apiUrl}`, request, { responseType: 'text' });
  }

  createProblemBulk(request: CreateProblemBulk): Observable<string> {
    return this.http.post(`${this.apiUrl}/bulk`, request, { responseType: 'text' });
  }
}
