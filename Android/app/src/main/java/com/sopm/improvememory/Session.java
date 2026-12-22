package com.sopm.improvememory;

import java.util.List;

/** Holds the test that is currently being taken. */
public class Session {

    private static Session current;

    public TestType type;
    public TestKind kind;
    public TestSettings settings;
    public List<Element> elements;

    public String[] textAnswers;
    public int[] choiceAnswers;
    public List<String> pictureCandidates;

    public long startMillis;
    public long recallStartMillis;
    public long endMillis;
    public boolean failed;
    public boolean saved;

    private Session() {
    }

    public static Session start(TestType type, TestKind kind, TestSettings settings, List<Element> elements) {
        Session s = new Session();
        s.type = type;
        s.kind = kind;
        s.settings = settings;
        s.elements = elements;
        s.textAnswers = new String[elements.size()];
        s.choiceAnswers = new int[elements.size()];
        for (int i = 0; i < s.choiceAnswers.length; i++) {
            s.choiceAnswers[i] = -1;
        }
        s.startMillis = System.currentTimeMillis();
        current = s;
        return s;
    }

    public static Session get() {
        return current;
    }

    public static void clear() {
        current = null;
    }

    public int correctCount() {
        int correct = 0;
        for (int i = 0; i < elements.size(); i++) {
            Element e = elements.get(i);
            if (e.kind == Element.Kind.PICTURE) {
                if (pictureCandidates != null && choiceAnswers[i] >= 0
                        && choiceAnswers[i] < pictureCandidates.size()
                        && pictureCandidates.get(choiceAnswers[i]).equals(e.picture)) {
                    correct++;
                }
            } else if (e.kind == Element.Kind.CARD) {
                if (choiceAnswers[i] == e.card) {
                    correct++;
                }
            } else if (e.matchesText(textAnswers[i])) {
                correct++;
            }
        }
        return correct;
    }

    /** Human readable answer for the results table. */
    public String answerDisplay(int i) {
        Element e = elements.get(i);
        if (e.kind == Element.Kind.PICTURE) {
            if (pictureCandidates != null && choiceAnswers[i] >= 0 && choiceAnswers[i] < pictureCandidates.size()) {
                return pictureCandidates.get(choiceAnswers[i]);
            }
            return null;
        }
        if (e.kind == Element.Kind.CARD) {
            return choiceAnswers[i] >= 0 ? Element.card(choiceAnswers[i]).displayText() : null;
        }
        String a = textAnswers[i];
        return a == null || a.trim().isEmpty() ? null : a.trim();
    }

    public boolean isCorrect(int i) {
        Element e = elements.get(i);
        if (e.kind == Element.Kind.PICTURE) {
            return pictureCandidates != null && choiceAnswers[i] >= 0
                    && choiceAnswers[i] < pictureCandidates.size()
                    && pictureCandidates.get(choiceAnswers[i]).equals(e.picture);
        }
        if (e.kind == Element.Kind.CARD) {
            return choiceAnswers[i] == e.card;
        }
        return e.matchesText(textAnswers[i]);
    }

    public int elapsedSeconds() {
        long end = endMillis > 0 ? endMillis : System.currentTimeMillis();
        return (int) Math.max(0, (end - startMillis) / 1000);
    }
}
