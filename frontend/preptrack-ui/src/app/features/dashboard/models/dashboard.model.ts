export interface DashboardOverview {
  totalProblems: number;
  solvedProblems: number;
  attemptedProblems: number;
  totalAttempts: number;
  currentStreak: number;
}

export interface DashboardToday {
  reviewsDue: number;
  reviewsCompleted: number;
  problemsSolved: number;
}

export interface WeakestTopic {
  topic: string;
  averageEase: number;
}

export interface RecentActivity {
  type: 'ATTEMPT' | 'REVIEW';
  problemId: number;
  problemTitle: string;
  difficulty: string;
  topic: string;
  result: string;
  occurredAt: string;
}

export interface DashboardResponse {
  overview: DashboardOverview;
  today: DashboardToday;
  weakestTopics: WeakestTopic[];
  recentActivity: RecentActivity[];
}

export type ProgressPeriod = 'SEVEN_DAYS' | 'THIRTY_DAYS' | 'NINETY_DAYS' | 'ONE_YEAR';

export interface ProgressData {
  date: string;
  solved: number;
  attempts: number;
  reviews: number;
}

export interface DashboardProgressResponse {
  period: ProgressPeriod;
  data: ProgressData[];
}

export interface TopicData {
  topic: string;
  total: number;
  attempted: number;
  solved: number;
  accuracy: number;
}

export interface TopicProgressResponse {
  topics: TopicData[];
}

export interface DashboardActivityItem {
  type: 'ATTEMPT' | 'REVIEW';
  problemId: number;
  problemTitle: string;
  result?: string;
  rating?: string;
  occurredAt: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}
