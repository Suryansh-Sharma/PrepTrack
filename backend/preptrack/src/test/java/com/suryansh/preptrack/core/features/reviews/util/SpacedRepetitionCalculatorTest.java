package com.suryansh.preptrack.core.features.reviews.util;

import com.suryansh.preptrack.core.features.reviews.util.SpacedRepetitionCalculator.Sm2Result;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpacedRepetitionCalculatorTest {

    @ParameterizedTest(name = "conf={0}, reps={1}, int={2}, ease={3} -> int={4}, reps={5}, ease={6}, lapsed={7}")
    @CsvSource({
            // First successful review (rep 0 -> interval 1, rep 1)
            "5, 0, 0, 2.5, 1, 1, 2.6, false",
            "4, 0, 1, 2.5, 1, 1, 2.5, false",
            "3, 0, 1, 2.5, 1, 1, 2.36, false",

            // Second successful review (rep 1 -> interval 6, rep 2)
            "5, 1, 1, 2.6, 6, 2, 2.7, false",
            "4, 1, 1, 2.5, 6, 2, 2.5, false",
            "3, 1, 1, 2.5, 6, 2, 2.36, false",

            // Subsequent successful reviews (rep >= 2 -> Math.round(interval * ease))
            "4, 2, 6, 2.5, 15, 3, 2.5, false",
            "5, 2, 6, 2.6, 16, 3, 2.7, false",
            "3, 3, 15, 2.36, 35, 4, 2.22, false",

            // Lapse boundary (confidence < 3 resets reps to 0, interval to 1, lapsed = true)
            "2, 4, 15, 2.5, 1, 0, 2.18, true",
            "1, 2, 6, 2.5, 1, 0, 1.96, true",
            "0, 3, 10, 2.5, 1, 0, 1.7, true",

            // Ease factor floor clamped at 1.3
            "1, 2, 6, 1.4, 1, 0, 1.3, true",
            "0, 0, 1, 1.3, 1, 0, 1.3, true",
            "3, 2, 6, 1.35, 8, 3, 1.3, false"
    })
    void calculateNextReviewReturnsExpectedSm2Result(
            int confidence,
            int currentReps,
            int currentInterval,
            double currentEase,
            int expectedInterval,
            int expectedReps,
            double expectedEase,
            boolean expectedLapsed
    ) {
        Sm2Result result = SpacedRepetitionCalculator.calculateNextReview(
                confidence, currentReps, currentInterval, currentEase
        );

        assertEquals(expectedInterval, result.interval());
        assertEquals(expectedReps, result.repetitions());
        assertEquals(expectedEase, result.easeFactor(), 0.0001);
        assertEquals(expectedLapsed, result.lapsed());
    }
}
