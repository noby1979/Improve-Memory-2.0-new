package com.sopm.improvememory;

import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

/**
 * Edits the same option groups as the original Options.ini:
 * Training / Exam / Cards, each for the three test kinds.
 */
public class OptionsActivity extends BaseActivity {

    private Options options;
    private int tab = 0; // 0 Training, 1 Exam, 2 Cards, 3 Other
    private TestKind kind = TestKind.TEXT_DIGITS;

    private TextView[] tabChips;
    private TextView[] kindChips;
    private EditText optElements;
    private EditText optTimer;
    private EditText optFrom;
    private EditText optTo;
    private CheckBox optNumbers;
    private CheckBox optText;
    private CheckBox optNoRepeat;
    private CheckBox optSerial;
    private CheckBox optExercises;
    private LinearLayout modulesBox;
    private LinearLayout rowNumberRange;
    private LinearLayout rowModules;
    private LinearLayout rowTimer;
    private View kindScroll;
    private LinearLayout formCard;
    private LinearLayout actionRow;
    private LinearLayout aboutCard;
    private TextView labelElements;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_options);

        options = new Options(this);

        ((TextView) findViewById(R.id.headerTitle)).setText("Options");
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            saveCurrent(false);
            finish();
        });

        tabChips = new TextView[]{
                findViewById(R.id.tabTraining),
                findViewById(R.id.tabExam),
                findViewById(R.id.tabCards),
                findViewById(R.id.tabOther)
        };
        for (int i = 0; i < tabChips.length; i++) {
            final int pos = i;
            tabChips[i].setOnClickListener(v -> switchTab(pos));
        }

        kindChips = new TextView[]{
                findViewById(R.id.optChipText),
                findViewById(R.id.optChipPictures),
                findViewById(R.id.optChipAll)
        };
        for (int i = 0; i < kindChips.length; i++) {
            final int pos = i;
            kindChips[i].setOnClickListener(v -> switchKind(TestKind.values()[pos]));
        }

        optElements = findViewById(R.id.optElements);
        optTimer = findViewById(R.id.optTimer);
        optFrom = findViewById(R.id.optFrom);
        optTo = findViewById(R.id.optTo);
        optNumbers = findViewById(R.id.optNumbers);
        optText = findViewById(R.id.optText);
        optNoRepeat = findViewById(R.id.optNoRepeat);
        optSerial = findViewById(R.id.optSerial);
        optExercises = findViewById(R.id.optExercises);
        modulesBox = findViewById(R.id.modulesBox);
        rowNumberRange = findViewById(R.id.rowNumberRange);
        rowModules = findViewById(R.id.rowModules);
        rowTimer = findViewById(R.id.rowTimer);
        kindScroll = findViewById(R.id.kindScroll);
        formCard = findViewById(R.id.formCard);
        actionRow = findViewById(R.id.actionRow);
        aboutCard = findViewById(R.id.aboutCard);
        labelElements = findViewById(R.id.labelElements);

        ((TextView) findViewById(R.id.aboutVersion)).setText("Version 2.0 \u00B7 Android edition");

        findViewById(R.id.btnSave).setOnClickListener(v -> saveCurrent(true));
        findViewById(R.id.btnDefaults).setOnClickListener(v -> confirmDefaults());

        loadSection();
    }

    private String section() {
        if (tab == 2) {
            return Options.CARDS;
        }
        return Options.sectionName(kind, tab == 1);
    }

    private void switchTab(int newTab) {
        if (newTab == tab) {
            return;
        }
        saveCurrent(false);
        tab = newTab;
        loadSection();
    }

    private void switchKind(TestKind newKind) {
        if (newKind == kind) {
            return;
        }
        saveCurrent(false);
        kind = newKind;
        loadSection();
    }

    private void loadSection() {
        selectChips(tabChips, tab);
        boolean other = tab == 3;

        formCard.setVisibility(other ? View.GONE : View.VISIBLE);
        actionRow.setVisibility(other ? View.GONE : View.VISIBLE);
        aboutCard.setVisibility(other ? View.VISIBLE : View.GONE);
        kindScroll.setVisibility(tab == 0 || tab == 1 ? View.VISIBLE : View.GONE);

        if (other) {
            return;
        }

        selectChips(kindChips, kind.ordinal());
        TestSettings s = options.load(section());

        labelElements.setText(tab == 2 ? "Number of decks" : "Number of elements");
        optElements.setText(String.valueOf(tab == 2 ? s.cardBlocks : s.elements));
        optTimer.setText(String.valueOf(s.timer));
        rowTimer.setVisibility(tab == 0 || tab == 2 ? View.VISIBLE : View.GONE);

        boolean picturesOnly = kind == TestKind.PICTURES && tab != 2;
        boolean contentOptions = tab != 2;
        optNumbers.setVisibility(picturesOnly || !contentOptions ? View.GONE : View.VISIBLE);
        rowNumberRange.setVisibility(picturesOnly || !contentOptions ? View.GONE : View.VISIBLE);
        optText.setVisibility(picturesOnly || !contentOptions ? View.GONE : View.VISIBLE);
        rowModules.setVisibility(picturesOnly || !contentOptions ? View.GONE : View.VISIBLE);

        optNumbers.setChecked(s.numbers);
        optText.setChecked(s.text);
        optFrom.setText(String.valueOf(s.numbersFrom));
        optTo.setText(String.valueOf(s.numbersTo));
        optNoRepeat.setVisibility(tab == 0 ? View.VISIBLE : View.GONE);
        optSerial.setChecked(s.showSerial);
        optExercises.setChecked(s.exercises);

        buildModuleChecks(s);
    }

    private void buildModuleChecks(TestSettings s) {
        modulesBox.removeAllViews();
        for (String name : Modules.list(this)) {
            CheckBox cb = new CheckBox(this);
            cb.setText(name);
            cb.setTextColor(0xFF1F2A44);
            cb.setChecked(s.modules.contains(name));
            cb.setTag(name);
            modulesBox.addView(cb);
        }
    }

    private void saveCurrent(boolean showToast) {
        if (tab == 3) {
            return;
        }
        int elements = parseInt(optElements, tab == 2 ? 1 : 20, 1, 1000);
        int timer = parseInt(optTimer, 6, 0, 600);
        int from = parseInt(optFrom, 0, 0, 99999);
        int to = parseInt(optTo, 100, 0, 99999);

        TestSettings s = new TestSettings();
        s.elements = elements;
        s.cardBlocks = elements;
        s.timer = timer;
        s.numbers = optNumbers.isChecked();
        s.text = optText.isChecked();
        s.pictures = kind != TestKind.TEXT_DIGITS || tab == 2;
        s.numbersFrom = from;
        s.numbersTo = to;
        s.showSerial = optSerial.isChecked();
        s.noRepeat = optNoRepeat.isChecked();
        s.exercises = optExercises.isChecked();
        for (int i = 0; i < modulesBox.getChildCount(); i++) {
            CheckBox cb = (CheckBox) modulesBox.getChildAt(i);
            if (cb.isChecked()) {
                s.modules.add((String) cb.getTag());
            }
        }
        options.save(section(), s);
        if (showToast) {
            Toast.makeText(this, "Options saved.", Toast.LENGTH_SHORT).show();
        }
    }

    private int parseInt(EditText field, int def, int min, int max) {
        int value;
        try {
            value = Integer.parseInt(field.getText().toString().trim());
        } catch (Exception e) {
            value = def;
        }
        return Math.max(min, Math.min(max, value));
    }

    private void confirmDefaults() {
        new AlertDialog.Builder(this)
                .setTitle("Restore defaults?")
                .setMessage("The options of this section will be reset to their original values.")
                .setPositiveButton("Restore", (d, w) -> {
                    options.restoreDefaults(section());
                    loadSection();
                    Toast.makeText(this, "Defaults restored.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        saveCurrent(false);
        super.onBackPressed();
    }
}
