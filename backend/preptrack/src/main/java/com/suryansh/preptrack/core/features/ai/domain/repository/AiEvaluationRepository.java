package com.suryansh.preptrack.core.features.ai.domain.repository;

import com.suryansh.preptrack.core.features.ai.domain.AiEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AiEvaluationRepository extends JpaRepository<AiEvaluation, Integer> {

    @Query("""
            SELECT e FROM AiEvaluation e
            WHERE e.attempt.id = :attemptId AND e.user.id = :userId
            ORDER BY e.createdAt DESC
            """)
    List<AiEvaluation> findByAttemptIdAndUserId(
            @Param("attemptId") Integer attemptId,
            @Param("userId") Integer userId
    );
}
