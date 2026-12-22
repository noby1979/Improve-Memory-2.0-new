package com.sopm.improvememory;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A snapshot of the options that apply to one test. The fields mirror the
 * keys of the original Options.ini.
 */
public class TestSettings {
    public int elements = 20;
    public int timer = 6;
    public boolean numbers = false;
    public boolean text = false;
    public boolean pictures = false;
    public int numbersFrom = 0;
    public int numbersTo = 100;
    public boolean exercises = false;
    public boolean showSerial = true;
    public boolean noRepeat = false;
    public Set<String> modules = new LinkedHashSet<>();
    public int cardBlocks = 1;

    public TestSettings copy() {
        TestSettings s = new TestSettings();
        s.elements = elements;
        s.timer = timer;
        s.numbers = numbers;
        s.text = text;
        s.pictures = pictures;
        s.numbersFrom = numbersFrom;
        s.numbersTo = numbersTo;
        s.exercises = exercises;
        s.showSerial = showSerial;
        s.noRepeat = noRepeat;
        s.modules = new LinkedHashSet<>(modules);
        s.cardBlocks = cardBlocks;
        return s;
    }
}
