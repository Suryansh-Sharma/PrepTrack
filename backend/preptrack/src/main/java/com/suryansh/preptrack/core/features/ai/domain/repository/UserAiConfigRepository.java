package com.suryansh.preptrack.core.features.ai.domain.repository;

import com.suryansh.preptrack.core.features.ai.domain.UserAiConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserAiConfigRepository extends JpaRepository<UserAiConfig, Integer> {

    @Query("SELECT c FROM UserAiConfig c WHERE c.user.id = :userId")
    Optional<UserAiConfig> findByUserId(@Param("userId") Integer userId);

    @Modifying
    @Query("DELETE FROM UserAiConfig c WHERE c.user.id = :userId")
    int deleteByUserId(@Param("userId") Integer userId);
}
