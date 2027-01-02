import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AiConfigResponse,
  AiEvaluationResponse,
  UpsertAiConfigRequest,
} from '../models/ai.model';

@Injectable({
  providedIn: 'root',
})
export class AiService {
  private readonly http = inject(HttpClient);
  private readonly configUrl = '/api/v1/me/ai-config';
  private readonly attemptsUrl = '/api/v1/attempts';

  getAiConfig(): Observable<AiConfigResponse> {
    return this.http.get<AiConfigResponse>(this.configUrl);
  }

  upsertAiConfig(request: UpsertAiConfigRequest): Observable<AiConfigResponse> {
    return this.http.put<AiConfigResponse>(this.configUrl, request);
  }

  deleteAiConfig(): Observable<void> {
    return this.http.delete<void>(this.configUrl);
  }

  evaluateAttempt(attemptId: number): Observable<AiEvaluationResponse> {
    return this.http.post<AiEvaluationResponse>(`${this.attemptsUrl}/${attemptId}/evaluate`, {});
  }

  getAttemptEvaluations(attemptId: number): Observable<AiEvaluationResponse[]> {
    return this.http.get<AiEvaluationResponse[]>(`${this.attemptsUrl}/${attemptId}/evaluations`);
  }
}
