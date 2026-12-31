package com.suryansh.preptrack.core.features.attempt.domain.repository;

import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AttemptRepository extends JpaRepository<Attempt,Integer> {
    Optional<Attempt> findByIdAndUserId(Integer id, Integer userId);
    Page<Attempt> findByProblemIdAndUserId(Integer problemId, Integer userId, Pageable pageable);

//    Dashboard related method
    @Query("select count (distinct a.problem.id) from Attempt a where a.user.id = :userId and a.result = 'SOLVED'")
    long getUserSolvedProblem(Integer userId);
    @Query("select count (distinct a.problem.id) from Attempt a where a.user.id = :userId")
    long getUserAttemptedProblem(Integer userId);
    @Query("select count(*) from Attempt a where a.user.id = :userId")
    long getUserTotalAttempts(Integer userId);
    @Query("SELECT COUNT(DISTINCT a.problem.id) FROM Attempt a WHERE a.user.id = :userId AND a.result = 'SOLVED' AND a.attemptedOn >= :startOfDay")
    long getUserSolvedProblemsToday(Integer userId, Instant startOfDay);
    @Query("SELECT a FROM Attempt a JOIN FETCH a.problem WHERE a.user.id = :userId ORDER BY a.attemptedOn DESC")
    List<Attempt> getRecentActivity(Integer userId, Pageable pageable);

    @Query(value = "SELECT DISTINCT DATE(attempted_on) FROM attempt WHERE user_id = :userId ORDER BY DATE(attempted_on) DESC", nativeQuery = true)
    List<java.sql.Date> findActivityDates(Integer userId);

    List<Attempt> findByUserIdAndAttemptedOnGreaterThanEqual(Integer userId, Instant startDate);

    @Query("SELECT a.problem.topic, a.problem.id, a.result FROM Attempt a WHERE a.user.id = :userId")
    List<Object[]> findAttemptedProblemsWithResult(Integer userId);

    @Query(
            value = "SELECT a FROM Attempt a JOIN FETCH a.problem WHERE a.user.id = :userId ORDER BY a.attemptedOn DESC",
            countQuery = "SELECT COUNT(a) FROM Attempt a WHERE a.user.id = :userId"
    )
    Page<Attempt> findByUserIdOrderByAttemptedOnDesc(Integer userId, Pageable pageable);
}
