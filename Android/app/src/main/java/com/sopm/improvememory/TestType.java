package com.sopm.improvememory;

/** The kinds of tests offered by the app. */
public enum TestType {
    INTRO, TRAINING, EXAM, CARDS;

    public String label() {
        switch (this) {
            case INTRO:
                return "Introductory Test";
            case TRAINING:
                return "Training";
            case EXAM:
                return "Exam";
            default:
                return "Cards Test";
        }
    }

    public static TestType fromName(String name) {
        try {
            return valueOf(name);
        } catch (Exception e) {
            return TRAINING;
        }
    }
}
