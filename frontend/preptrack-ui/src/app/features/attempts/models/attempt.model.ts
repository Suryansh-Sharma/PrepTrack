export type AttemptResult = 'SOLVED' | 'PARTIALLY_SOLVED' | 'FAILED';

export interface AttemptDetails {
  attemptedOn: string;
  timeTakenMinutes: number;
  confidence: number;
  assistanceLevel: string;
  result: AttemptResult;
  approachNotes?: string;
  solutionCode?: string;
  language: string;
}

export interface CreateAttemptRequest extends AttemptDetails {
  problemId: number;
}

export interface UpdateAttemptRequest extends AttemptDetails {
  attemptId: number;
}

export interface AttemptResponse extends AttemptDetails {
  id: number;
  problemId: number;
  createdAt: string;
}
