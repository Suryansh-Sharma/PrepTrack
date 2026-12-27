export interface ReviewItem {
  id: number;
  problemId: number;
  problemTitle: string;
  nextReviewDate: string;
  intervalDays: number;
  repetition: number;
  easeFactor: number;
  lapsed: boolean;
  completedAt: string | null;
  lastReviewedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CompleteReviewRequest {
  confidence: number; // 1 (Again) to 5 (Easy)
}

export interface ReviewHistoryItem {
  id: number;
  problemId: number;
  problemTitle: string;
  reviewedAt: string;
  intervalDays: number;
  repetition: number | null;
  easeFactor: number;
  lapsed: boolean;
}
