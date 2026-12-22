package com.sopm.improvememory;

/**
 * One item shown during a test: text, a number, a picture or a playing card.
 */
public class Element {

    public enum Kind { TEXT, NUMBER, PICTURE, CARD }

    public static final String[] SUITS = {"\u2660", "\u2665", "\u2666", "\u2663"};
    public static final String[] RANK_NAMES = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};

    public final Kind kind;
    public final String text;      // TEXT / NUMBER value
    public final String picture;   // asset path for PICTURE
    public final int card;         // 0..51 for CARD (suit * 13 + rank)

    private Element(Kind kind, String text, String picture, int card) {
        this.kind = kind;
        this.text = text;
        this.picture = picture;
        this.card = card;
    }

    public static Element text(String value) {
        return new Element(Kind.TEXT, value, null, -1);
    }

    public static Element number(String value) {
        return new Element(Kind.NUMBER, value, null, -1);
    }

    public static Element picture(String assetPath) {
        return new Element(Kind.PICTURE, null, assetPath, -1);
    }

    public static Element card(int index) {
        return new Element(Kind.CARD, null, null, index);
    }

    public String cardRank() {
        return RANK_NAMES[card % 13];
    }

    public String cardSuit() {
        return SUITS[card / 13];
    }

    public boolean isRedCard() {
        int suit = card / 13;
        return suit == 1 || suit == 2;
    }

    public String displayText() {
        switch (kind) {
            case TEXT:
            case NUMBER:
                return text;
            case CARD:
                return cardRank() + cardSuit();
            default:
                return "Picture";
        }
    }

    /** True when a typed answer matches this element. */
    public boolean matchesText(String answer) {
        if (answer == null) {
            return false;
        }
        String a = answer.trim();
        if (a.isEmpty()) {
            return false;
        }
        if (kind == Kind.NUMBER) {
            return normalizeNumber(a).equals(normalizeNumber(text));
        }
        return a.equalsIgnoreCase(text.trim());
    }

    private static String normalizeNumber(String s) {
        s = s.trim();
        try {
            return String.valueOf(Long.parseLong(s));
        } catch (NumberFormatException e) {
            return s.toLowerCase();
        }
    }
}
