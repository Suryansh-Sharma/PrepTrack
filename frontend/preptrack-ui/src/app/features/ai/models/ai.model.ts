export interface AiConfigResponse {
  configured: boolean;
  provider: string | null;
  baseUrl: string | null;
  model: string | null;
  keyHint: string | null;
  updatedAt: string | null;
}

export interface UpsertAiConfigRequest {
  provider: string;
  baseUrl: string;
  model: string;
  apiKey: string;
}

export interface AiEvaluationResponse {
  id: number;
  attemptId: number;
  provider: string;
  model: string;
  summary: string;
  timeComplexity: string | null;
  spaceComplexity: string | null;
  bugsOrEdgeCases: string[];
  suggestions: string[];
  score: number | null;
  tokensUsed: number | null;
  latencyMs: number | null;
  degraded: boolean;
  createdAt: string;
}
