package com.sopm.improvememory;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Builds the element sequence for a test from the selected options. */
public class ContentGenerator {

    private static final Random RANDOM = new Random();

    public static List<Element> generate(Context context, TestKind kind, TestSettings s) {
        int count = Math.max(1, Math.min(1000, s.elements));
        String[] pictures = Modules.pictures(context);
        List<String> words = new ArrayList<>();
        for (String module : s.modules) {
            words.addAll(Modules.lines(context, module));
        }

        List<Element> out = new ArrayList<>(count);
        Set<String> used = new HashSet<>();

        for (int i = 0; i < count; i++) {
            Element e = null;
            for (int attempt = 0; attempt < 30 && e == null; attempt++) {
                e = randomElement(kind, s, pictures, words);
                if (e != null && s.noRepeat && used.contains(key(e))) {
                    e = null;
                }
            }
            if (e == null) {
                e = randomElement(kind, s, pictures, words);
            }
            if (e == null) {
                e = Element.number("1");
            }
            used.add(key(e));
            out.add(e);
        }
        return out;
    }

    private static String key(Element e) {
        switch (e.kind) {
            case PICTURE:
                return "P:" + e.picture;
            case CARD:
                return "C:" + e.card;
            default:
                return "T:" + e.text;
        }
    }

    private static Element randomElement(TestKind kind, TestSettings s, String[] pictures, List<String> words) {
        boolean numbersAvailable = s.numbers;
        boolean textAvailable = s.text && !words.isEmpty();
        boolean picturesAvailable = pictures.length > 0;

        if (kind == TestKind.PICTURES) {
            return picturesAvailable ? picture(pictures) : null;
        }
        if (kind == TestKind.TEXT_DIGITS) {
            if (!numbersAvailable && !textAvailable) {
                numbersAvailable = true;
            }
            if (numbersAvailable && textAvailable) {
                return RANDOM.nextBoolean() ? number(s) : text(words);
            }
            return numbersAvailable ? number(s) : text(words);
        }
        // All modules: a mix of every enabled type, pictures always allowed.
        List<Integer> types = new ArrayList<>();
        if (numbersAvailable) {
            types.add(0);
        }
        if (textAvailable) {
            types.add(1);
        }
        if (picturesAvailable) {
            types.add(2);
        }
        if (types.isEmpty()) {
            return words.isEmpty() ? Element.number("1") : text(words);
        }
        int t = types.get(RANDOM.nextInt(types.size()));
        if (t == 0) {
            return number(s);
        }
        if (t == 1) {
            return text(words);
        }
        return picture(pictures);
    }

    private static Element number(TestSettings s) {
        int from = Math.min(s.numbersFrom, s.numbersTo);
        int to = Math.max(s.numbersFrom, s.numbersTo);
        from = Math.max(0, from);
        to = Math.max(from, to);
        int value = from + RANDOM.nextInt(to - from + 1);
        if (to <= 99) {
            return Element.number(String.format("%02d", value));
        }
        return Element.number(String.valueOf(value));
    }

    private static Element text(List<String> words) {
        return Element.text(words.get(RANDOM.nextInt(words.size())));
    }

    private static Element picture(String[] pictures) {
        return Element.picture(pictures[RANDOM.nextInt(pictures.length)]);
    }

    /** A shuffled deck (or several decks) of cards. */
    public static List<Element> generateCards(int blocks) {
        blocks = Math.max(1, Math.min(10, blocks));
        List<Element> out = new ArrayList<>();
        for (int b = 0; b < blocks; b++) {
            List<Integer> deck = new ArrayList<>();
            for (int i = 0; i < 52; i++) {
                deck.add(i);
            }
            Collections.shuffle(deck, RANDOM);
            for (int card : deck) {
                out.add(Element.card(card));
            }
        }
        return out;
    }
}
