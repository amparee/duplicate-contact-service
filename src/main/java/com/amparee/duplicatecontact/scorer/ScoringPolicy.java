package com.amparee.duplicatecontact.scorer;

import com.amparee.duplicatecontact.model.MatchAccuracy;

public final class ScoringPolicy {

    private ScoringPolicy() {
    }

    public static final int EXACT_EMAIL = 50;
    public static final int EXACT_FIRST_NAME = 15;
    public static final int SIMILAR_FIRST_NAME = 5;
    public static final int EXACT_LAST_NAME = 20;
    public static final int EXACT_ZIP_CODE = 10;
    public static final int SIMILAR_ADDRESS = 15;

    public static final int HIGH_THRESHOLD = 70;
    public static final int MEDIUM_THRESHOLD = 40;
    public static final int LOW_THRESHOLD = 25;

    public static MatchAccuracy toAccuracy(int score) {
        if (score >= HIGH_THRESHOLD) {
            return MatchAccuracy.HIGH;
        }
        if (score >= MEDIUM_THRESHOLD) {
            return MatchAccuracy.MEDIUM;
        }
        if (score >= LOW_THRESHOLD) {
            return MatchAccuracy.LOW;
        }

        return null;
    }
}