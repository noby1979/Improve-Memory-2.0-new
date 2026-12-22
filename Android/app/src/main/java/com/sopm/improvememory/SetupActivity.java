package com.sopm.improvememory;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import java.util.List;

/** Chooses the test kind, shows a summary of the options and starts a test. */
public class SetupActivity extends BaseActivity {

    public static final String EXTRA_TYPE = "type";

    private TestType type;
    private TestKind kind;
    private Options options;
    private TextView[] kindChips;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);

        type = TestType.fromName(getIntent().getStringExtra(EXTRA_TYPE));
        options = new Options(this);
        String savedKind = getSharedPreferences("ui", MODE_PRIVATE).getString("lastKind", TestKind.TEXT_DIGITS.name());
        try {
            kind = TestKind.valueOf(savedKind);
        } catch (Exception e) {
            kind = TestKind.TEXT_DIGITS;
        }

        TextView title = findViewById(R.id.headerTitle);
        title.setText(type.label());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        kindChips = new TextView[]{
                findViewById(R.id.chipText),
                findViewById(R.id.chipPictures),
                findViewById(R.id.chipAll)
        };
        for (int i = 0; i < kindChips.length; i++) {
            final int pos = i;
            kindChips[i].setOnClickListener(v -> {
                kind = TestKind.values()[pos];
                getSharedPreferences("ui", MODE_PRIVATE).edit().putString("lastKind", kind.name()).apply();
                refresh();
            });
        }

        if (type == TestType.CARDS) {
            findViewById(R.id.kindRow).setVisibility(android.view.View.GONE);
            findViewById(R.id.kindLabel).setVisibility(android.view.View.GONE);
        }

        findViewById(R.id.btnEditOptions).setOnClickListener(v ->
                startActivity(new Intent(this, OptionsActivity.class)));

        ((Button) findViewById(R.id.btnStart)).setText(
                type == TestType.CARDS ? "Start cards test" : "Start");

        findViewById(R.id.btnStart).setOnClickListener(v -> startTest());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        selectChips(kindChips, kind.ordinal());
        TextView summary = findViewById(R.id.summaryText);
        TextView note = findViewById(R.id.setupNote);
        note.setVisibility(android.view.View.GONE);

        if (type == TestType.CARDS) {
            TestSettings s = options.load(Options.CARDS);
            summary.setText("Decks of cards: " + s.cardBlocks
                    + " (" + s.cardBlocks * 52 + " cards)\n"
                    + "Timer: " + (s.timer == 0 ? "unlimited" : s.timer + " s per card") + "\n"
                    + "Exercises after memorizing: yes");
        } else if (type == TestType.INTRO) {
            TestSettings s = options.load(Options.sectionName(kind, false));
            summary.setText("Elements: 20\n"
                    + "Timer: 6 s per element\n"
                    + "Content: " + contentSummary(s)
                    + "\nExercises after memorizing: yes");
            note.setText("The Introductory Test uses fixed settings. Choose the test kind above; the content options come from the Training options.");
            note.setVisibility(android.view.View.VISIBLE);
        } else {
            TestSettings s = options.load(Options.sectionName(kind, type == TestType.EXAM));
            String timerLine = type == TestType.EXAM
                    ? "Time limit: 2 minutes to view all elements\n"
                    : "Timer: " + (s.timer == 0 ? "unlimited" : s.timer + " s per element") + "\n";
            summary.setText("Elements: " + s.elements + "\n"
                    + timerLine
                    + "Content: " + contentSummary(s) + "\n"
                    + "Serial numbers: " + (s.showSerial ? "yes" : "no") + "\n"
                    + "Exercises after memorizing: " + (s.exercises ? "yes" : "no"));
        }
    }

    private String contentSummary(TestSettings s) {
        if (kind == TestKind.PICTURES) {
            return "Pictures";
        }
        StringBuilder sb = new StringBuilder();
        if (s.numbers) {
            sb.append("Numbers ").append(s.numbersFrom).append("-").append(s.numbersTo);
        }
        if (s.text) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append("Text");
            if (!s.modules.isEmpty()) {
                sb.append(" (").append(String.join(", ", s.modules)).append(")");
            }
        }
        if (kind == TestKind.ALL_MODULES) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append("Pictures");
        }
        if (sb.length() == 0) {
            sb.append("Pictures");
        }
        return sb.toString();
    }

    private void startTest() {
        TestSettings settings;
        List<Element> elements;
        TestKind sessionKind = kind;

        if (type == TestType.CARDS) {
            settings = options.load(Options.CARDS);
            elements = ContentGenerator.generateCards(settings.cardBlocks);
            sessionKind = TestKind.ALL_MODULES;
        } else if (type == TestType.INTRO) {
            settings = options.load(Options.sectionName(kind, false));
            settings.elements = 20;
            settings.timer = 6;
            settings.exercises = true;
            settings.showSerial = true;
            elements = ContentGenerator.generate(this, kind, settings);
        } else {
            settings = options.load(Options.sectionName(kind, type == TestType.EXAM));
            elements = ContentGenerator.generate(this, kind, settings);
        }

        Session.start(type, sessionKind, settings, elements);
        startActivity(new Intent(this, MemorizeActivity.class));
        finish();
    }
}
