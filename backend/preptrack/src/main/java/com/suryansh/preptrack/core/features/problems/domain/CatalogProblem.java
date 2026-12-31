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
@Table(name = "catalog_problem")
public class CatalogProblem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private  String title;
    private String topic;
    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;
    private String externalLink;
    private Instant createdAt;
    private Instant updatedAt;
    private String source;
    private String externalProblemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private AppUser createdBy;

    public enum Difficulty{
        EASY,
        MEDIUM,
        HARD
    }
}
