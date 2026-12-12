package com.suryansh.preptrack.core.features.problems.domain.repository;

import com.suryansh.preptrack.core.features.problems.domain.UserProblem;
import com.suryansh.preptrack.core.features.problems.domain.UserProblemId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserProblemRepository extends JpaRepository<UserProblem, UserProblemId>, JpaSpecificationExecutor<UserProblem> {

}
