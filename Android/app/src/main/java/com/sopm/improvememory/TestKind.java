package com.sopm.improvememory;

/** What elements a test shows: text/digits, pictures or everything. */
public enum TestKind {
    TEXT_DIGITS, PICTURES, ALL_MODULES;

    public String label() {
        switch (this) {
            case TEXT_DIGITS:
                return "Text and Digits";
            case PICTURES:
                return "Pictures";
            default:
                return "All Modules";
        }
    }

    /** Prefix used in the saved options, mirroring the original Options.ini. */
    public String sectionPrefix() {
        switch (this) {
            case TEXT_DIGITS:
                return "WORDS";
            case PICTURES:
                return "PICTURES";
            default:
                return "MIXED";
        }
    }
}
