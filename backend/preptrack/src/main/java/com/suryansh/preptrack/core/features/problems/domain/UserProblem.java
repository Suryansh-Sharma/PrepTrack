package com.suryansh.preptrack.core.features.problems.domain;

import com.suryansh.preptrack.core.features.auth.domain.AppUser;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "user_problem")
public class UserProblem {
    @EmbeddedId
    private UserProblemId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("problemId")
    @JoinColumn(name = "problem_id", nullable = false)
    private CatalogProblem problem;

    private boolean isArchived;
    private String personalNotes;
    private Instant createdAt;

}
