package com.suryansh.preptrack.core.features.attempt.domain;

import com.suryansh.preptrack.core.features.attempt.command.AttemptDetailsCommand;
import com.suryansh.preptrack.core.features.auth.domain.AppUser;
import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "attempt")
public class Attempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Instant attemptedOn;
    private Integer timeTakenMinutes;
    private Integer confidence;
    private String assistanceLevel;
    @Enumerated(EnumType.STRING)
    private RESULT result;
    private String approachNotes;
    private String solutionCode;
    private String language;
    private Instant createdAt;

    // Foreign Key
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id")
    private CatalogProblem problem;

    public void updateDetails(AttemptDetailsCommand command) {
        this.attemptedOn = command.attemptedOn();
        this.timeTakenMinutes = command.timeTakenMinutes();
        this.confidence = command.confidence();
        this.assistanceLevel = command.assistanceLevel();
        this.result = command.result();
        this.approachNotes = command.approachNotes();
        this.solutionCode = command.solutionCode();
        this.language = command.language();
    }

    public static Attempt create(AttemptDetailsCommand command, AppUser user, CatalogProblem problem) {
        Attempt attempt = new Attempt();
        attempt.updateDetails(command);
        attempt.setUser(user);
        attempt.setProblem(problem);
        attempt.setCreatedAt(Instant.now());
        return attempt;
    }

    public enum RESULT{
        SOLVED,
        PARTIALLY_SOLVED,
        FAILED
    }
}
