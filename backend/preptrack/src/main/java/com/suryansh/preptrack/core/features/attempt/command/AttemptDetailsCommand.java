package com.suryansh.preptrack.core.features.attempt.command;

import com.suryansh.preptrack.core.features.attempt.domain.Attempt;

import java.time.Instant;

public interface AttemptDetailsCommand {
    Instant attemptedOn();
    Integer timeTakenMinutes();
    Integer confidence();
    String assistanceLevel();
    Attempt.RESULT result();
    String approachNotes();
    String solutionCode();
    String language();
}
