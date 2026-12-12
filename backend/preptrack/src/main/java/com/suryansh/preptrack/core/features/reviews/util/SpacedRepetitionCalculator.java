package com.suryansh.preptrack.core.features.reviews.util;

public class SpacedRepetitionCalculator {
    public static Sm2Result calculateNextReview(int confidence, int currentRepetitions, int currentInterval, double currentEaseFactor) {
        int nextInterval;
        int nextRepetitions;
        double nextEaseFactor;
        boolean lapsed = false;

//        If confidence >= 3, they remembered it.
        if (confidence >= 3) {
            if (currentRepetitions == 0) {
                nextInterval = 1;
            } else if (currentRepetitions == 1) {
                nextInterval = 6;
            } else {
                nextInterval = (int) Math.round(currentInterval * currentEaseFactor);
            }
            nextRepetitions = currentRepetitions + 1;
        }
//        If confidence < 3, they forgot it (lapse).
        else {
            nextRepetitions = 0;
            nextInterval = 1;
            lapsed = true;
        }
//        New Ease Factor using standard Sm2 Formula.
        nextEaseFactor = currentEaseFactor + (0.1 - (5 - confidence) * (0.08 + (5 - confidence) * 0.02));
        if (nextEaseFactor < 1.3) {
            nextEaseFactor = 1.3;
        }
        return new Sm2Result(nextInterval, nextRepetitions, nextEaseFactor, lapsed);
    }

    public record Sm2Result(int interval, int repetitions, double easeFactor, boolean lapsed) {
    }
}
