com.suryansh.preptrack
│
├── core/
│   ├── config/
│   │   ├── JacksonConfig.java
│   │   ├── OpenApiConfig.java
│   │   └── SchedulingConfig.java
│   │
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   ├── ResourceNotFoundException.java
│   │   ├── ConflictException.java
│   │   └── ValidationException.java
│   │
│   ├── security/
│   │   ├── CurrentUser.java
│   │   ├── CurrentUserProvider.java
│   │   ├── JwtAuthenticationFilter.java
│   │   └── SecurityConfig.java
│   │
│   ├── web/
│   │   ├── PageResponse.java
│   │   ├── ErrorResponse.java
│   │   └── ApiResponse.java
│   │
│   └── persistence/
│       └── BaseEntity.java
│
└── features/
│
├── auth/
│
├── problems/
│   ├── controller/
│   │   ├── ProblemController.java
│   │   └── UserProblemController.java
│   │
│   ├── dto/
│   │   ├── request/
│   │   │   ├── CreateProblemRequest.java
│   │   │   ├── UpdateProblemRequest.java
│   │   │   ├── ProblemFilterRequest.java
│   │   │   └── UpdateUserProblemRequest.java
│   │   │
│   │   └── response/
│   │       ├── ProblemResponse.java
│   │       └── UserProblemResponse.java
│   │
│   ├── command/
│   │   ├── create-problem/
│   │   │   ├── CreateProblemCommand.java
│   │   │   └── CreateProblemHandler.java
│   │   │
│   │   ├── update-problem/
│   │   │   ├── UpdateProblemCommand.java
│   │   │   └── UpdateProblemHandler.java
│   │   │
│   │   ├── delete-problem/
│   │   │   ├── DeleteProblemCommand.java
│   │   │   └── DeleteProblemHandler.java
│   │   │
│   │   ├── add-to-user/
│   │   │   ├── AddProblemToUserCommand.java
│   │   │   └── AddProblemToUserHandler.java
│   │   │
│   │   ├── update-user-problem/
│   │   │   ├── UpdateUserProblemCommand.java
│   │   │   └── UpdateUserProblemHandler.java
│   │   │
│   │   └── remove-from-user/
│   │       ├── RemoveUserProblemCommand.java
│   │       └── RemoveUserProblemHandler.java
│   │
│   ├── query/
│   │   ├── get-problems/
│   │   │   ├── GetProblemsQuery.java
│   │   │   └── GetProblemsHandler.java
│   │   │
│   │   ├── get-problem/
│   │   │   ├── GetProblemQuery.java
│   │   │   └── GetProblemHandler.java
│   │   │
│   │   └── get-user-problems/
│   │       ├── GetUserProblemsQuery.java
│   │       └── GetUserProblemsHandler.java
│   │
│   ├── domain/
│   │   ├── CatalogProblem.java
│   │   ├── UserProblem.java
│   │   ├── Difficulty.java
│   │   └── repository/
│   │       ├── ProblemRepository.java
│   │       └── UserProblemRepository.java
│   │
│   └── infrastructure/
│       └── persistence/
│           ├── ProblemQueryRepository.java
│           └── ProblemQueryRepositoryImpl.java
│
├── attempts/
│   ├── controller/
│   │   └── AttemptController.java
│   │
│   ├── dto/
│   │   ├── request/
│   │   │   ├── CreateAttemptRequest.java
│   │   │   ├── UpdateAttemptRequest.java
│   │   │   └── AttemptFilterRequest.java
│   │   │
│   │   └── response/
│   │       └── AttemptResponse.java
│   │
│   ├── command/
│   │   ├── create-attempt/
│   │   ├── update-attempt/
│   │   └── delete-attempt/
│   │
│   ├── query/
│   │   ├── get-attempt/
│   │   ├── get-problem-attempts/
│   │   └── get-user-attempts/
│   │
│   ├── domain/
│   │   ├── Attempt.java
│   │   ├── AttemptOutcome.java
│   │   └── repository/
│   │       └── AttemptRepository.java
│   │
│   └── infrastructure/
│       └── persistence/
│           └── AttemptQueryRepository.java
│
├── reviews/
│   ├── controller/
│   │   └── ReviewController.java
│   │
│   ├── dto/
│   │   ├── request/
│   │   │   └── CompleteReviewRequest.java
│   │   │
│   │   └── response/
│   │       ├── ReviewResponse.java
│   │       └── ReviewHistoryResponse.java
│   │
│   ├── command/
│   │   └── complete-review/
│   │       ├── CompleteReviewCommand.java
│   │       └── CompleteReviewHandler.java
│   │
│   ├── query/
│   │   ├── get-due-reviews/
│   │   ├── get-upcoming-reviews/
│   │   ├── get-review-history/
│   │   └── get-problem-review/
│   │
│   ├── domain/
│   │   ├── ReviewSchedule.java
│   │   ├── SpacedRepetitionPolicy.java
│   │   └── repository/
│   │       └── ReviewScheduleRepository.java
│   │
│   └── infrastructure/
│       └── persistence/
│           └── ReviewQueryRepository.java
│
└── dashboard/
├── controller/
│   └── DashboardController.java
│
├── dto/
│   └── response/
│       ├── DashboardResponse.java
│       ├── DashboardSummaryResponse.java
│       ├── ProgressResponse.java
│       ├── TopicProgressResponse.java
│       └── ActivityResponse.java
│
├── query/
│   ├── get-dashboard/
│   │   ├── GetDashboardQuery.java
│   │   └── GetDashboardHandler.java
│   │
│   ├── get-progress/
│   ├── get-topic-progress/
│   └── get-activity/
│
└── infrastructure/
└── persistence/
└── DashboardQueryRepository.java


// API DOCUMENTATION 


/api/v1

├── problems
│   ├── GET    /problems
│   ├── POST   /problems
│   ├── GET    /problems/{problemId}
│   ├── PUT    /problems/{problemId}
│   └── DELETE /problems/{problemId}
│
├── me
│   ├── /problems
│   │   ├── GET    /me/problems
│   │   ├── GET    /me/problems/{problemId}
│   │   ├── POST   /me/problems/{problemId}
│   │   ├── PATCH  /me/problems/{problemId}
│   │   └── DELETE /me/problems/{problemId}
│   │
│   ├── /attempts
│   │   └── GET    /me/attempts
│   │
│   ├── /reviews
│   │   ├── GET /me/reviews/due
│   │   ├── GET /me/reviews/upcoming
│   │   └── GET /me/reviews/history
│   │
│   └── /dashboard
│       ├── GET /me/dashboard
│       ├── GET /me/dashboard/progress
│       ├── GET /me/dashboard/topics
│       └── GET /me/dashboard/activity
│
├── problems/{problemId}
│   ├── /attempts
│   │   ├── POST   /problems/{problemId}/attempts
│   │   └── GET    /problems/{problemId}/attempts
│   │
│   └── /review
│       ├── GET  /problems/{problemId}/review
│       └── POST /problems/{problemId}/reviews
│
└── attempts
├── GET    /attempts/{attemptId}
├── PUT    /attempts/{attemptId}
└── DELETE /attempts/{attemptId}