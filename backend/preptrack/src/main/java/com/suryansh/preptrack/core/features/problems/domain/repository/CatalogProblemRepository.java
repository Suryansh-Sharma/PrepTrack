package com.suryansh.preptrack.core.features.problems.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface CatalogProblemRepository extends JpaRepository<CatalogProblem, Integer>, JpaSpecificationExecutor<CatalogProblem> {
    Optional<CatalogProblem> findByTitle(String title);

    // Method for Dashboard.
    @Query("select count(c) from CatalogProblem c")
    long countTotalProblem();

    @Query("SELECT c.topic, COUNT(c) FROM CatalogProblem c GROUP BY c.topic")
    List<Object[]> countProblemsByTopic();
}
