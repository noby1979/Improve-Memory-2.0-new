package com.sopm.improvememory;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Persistent options, stored per test section like the original Options.ini
 * (e.g. "WORDS_Training", "MIXED_Exam", "Cards").
 */
public class Options {

    public static final String CARDS = "Cards";
    private static final String PREFS = "improve_memory_options";

    private final SharedPreferences sp;

    public Options(Context context) {
        sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String sectionName(TestKind kind, boolean exam) {
        return kind.sectionPrefix() + (exam ? "_Exam" : "_Training");
    }

    public TestSettings defaults(String section) {
        TestSettings s = new TestSettings();
        if (CARDS.equals(section)) {
            s.elements = 1;
            s.timer = 6;
            return s;
        }
        if (section.startsWith("WORDS")) {
            s.numbers = true;
            s.modules.add("ABC");
        } else if (section.startsWith("PICTURES")) {
            s.pictures = true;
        } else {
            s.numbers = true;
            s.pictures = true;
            s.modules.add("ABC");
        }
        if (section.endsWith("_Exam")) {
            s.exercises = true;
            s.timer = 0;
        }
        return s;
    }

    public TestSettings load(String section) {
        TestSettings d = defaults(section);
        TestSettings s = new TestSettings();
        s.elements = sp.getInt(section + ".Elements", d.elements);
        s.timer = sp.getInt(section + ".Timer", d.timer);
        s.numbers = sp.getBoolean(section + ".Elements_Numbers", d.numbers);
        s.text = sp.getBoolean(section + ".Elements_Text", d.text);
        s.pictures = sp.getBoolean(section + ".Elements_Pictures", d.pictures);
        s.numbersFrom = sp.getInt(section + ".NumbersFrom", d.numbersFrom);
        s.numbersTo = sp.getInt(section + ".NumbersTo", d.numbersTo);
        s.exercises = sp.getBoolean(section + ".DoExercizes", d.exercises);
        s.showSerial = sp.getBoolean(section + ".ShowSerialNumber", d.showSerial);
        s.noRepeat = sp.getBoolean(section + ".UnReapeat", d.noRepeat);
        Set<String> mods = sp.getStringSet(section + ".MODULES", null);
        s.modules = mods != null ? new LinkedHashSet<>(mods) : d.modules;
        if (CARDS.equals(section)) {
            s.cardBlocks = s.elements;
        }
        return s;
    }

    public void save(String section, TestSettings s) {
        sp.edit()
                .putInt(section + ".Elements", s.elements)
                .putInt(section + ".Timer", s.timer)
                .putBoolean(section + ".Elements_Numbers", s.numbers)
                .putBoolean(section + ".Elements_Text", s.text)
                .putBoolean(section + ".Elements_Pictures", s.pictures)
                .putInt(section + ".NumbersFrom", s.numbersFrom)
                .putInt(section + ".NumbersTo", s.numbersTo)
                .putBoolean(section + ".DoExercizes", s.exercises)
                .putBoolean(section + ".ShowSerialNumber", s.showSerial)
                .putBoolean(section + ".UnReapeat", s.noRepeat)
                .putStringSet(section + ".MODULES", new LinkedHashSet<>(s.modules))
                .apply();
    }

    public void restoreDefaults(String section) {
        save(section, defaults(section));
    }
}
