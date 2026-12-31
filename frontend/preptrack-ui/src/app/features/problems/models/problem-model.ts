export type ProblemResponse = {
  id: number;
  title: string;
  topic: string;
  difficulty: DIFFICULTY;
  externalLink: string;
  createdAt: string;
  updatedAt: string;
  source: string;
  externalProblemId: string;
  createdBy: {
    id: number;
    displayName: string;
  };
};

export interface UserProblemResponse {
  problem: ProblemResponse;
  isArchived: boolean;
  personalNotes: string | null;
  createdAt: string;
}

export interface AddToUserRequest {
  problemId: number;
  personalNotes?: string;
}

export interface UpdateUserProblemRequest {
  problemId: number;
  isArchived: boolean;
  note: string;
}

export enum DIFFICULTY {
  EASY = 'EASY',
  MEDIUM = 'MEDIUM',
  HARD = 'HARD',
}

export type CreateOrUpdateProblem = {
  title: string;
  topic: string;
  difficulty: DIFFICULTY;
  externalLink: string;
  source: string;
  externalProblemId: string;
};

export type ProblemsResponsePage = {
  content: Array<ProblemResponse>;
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
};

export type CreateBulkProblem = {
  problems: Array<CreateOrUpdateProblem>;
};

export interface ProblemFilter {
  search?: string;
  topic?: string;
  difficulty?: DIFFICULTY;
  sortBy?: string;
  sortDirection?: 'ASC' | 'DESC';
  page?: number;
  size?: number;
}
