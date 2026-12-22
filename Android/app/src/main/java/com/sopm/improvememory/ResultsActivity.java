package com.sopm.improvememory;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/** Summary and answer table after a test. */
public class ResultsActivity extends BaseActivity {

    private Session s;
    private int rowIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        s = Session.get();
        if (s == null || s.elements == null) {
            goHome();
            return;
        }
        setContentView(R.layout.activity_results);

        ((TextView) findViewById(R.id.headerTitle)).setText("Results");
        findViewById(R.id.btnBack).setOnClickListener(v -> goHome());

        if (!s.saved) {
            StatsRepo.add(this, s);
            s.saved = true;
        }

        int total = s.elements.size();
        int correct = s.correctCount();
        int mistakes = total - correct;
        int percent = total > 0 ? Math.round(correct * 100f / total) : 0;
        int seconds = s.elapsedSeconds();

        TextView headline = findViewById(R.id.resultHeadline);
        TextView score = findViewById(R.id.resultScore);
        TextView details = findViewById(R.id.resultDetails);

        headline.setText(s.failed ? "Test failed" : "Test complete");
        score.setText(s.failed
                ? "You did not finish within the 2 minute limit."
                : correct + " of " + total + " correct (" + percent + "%)");
        details.setText("Mistakes: " + mistakes
                + "\nTime: " + formatTime(seconds)
                + "\nAverage per element: " + String.format(Locale.US, "%.1f s",
                total > 0 ? seconds / (float) total : 0f));

        if (s.type == TestType.EXAM && !s.failed) {
            LinearLayout gradeCard = findViewById(R.id.gradeCard);
            gradeCard.setVisibility(View.VISIBLE);
            int skillIndex = Math.round((percent - 50) * 1.6f);
            String grade = percent >= 90 ? "Excellent"
                    : percent >= 75 ? "Good"
                    : percent >= 60 ? "Satisfactory"
                    : percent >= 40 ? "Unsatisfactory" : "Poor";
            ((TextView) findViewById(R.id.gradeTitle)).setText("Memorization skill index: " + skillIndex);
            ((TextView) findViewById(R.id.gradeText)).setText("Grade: " + grade
                    + ". The index compares you to the norm of 0, which corresponds to a beginner remembering about half of the elements.");
        }

        if (s.failed) {
            findViewById(R.id.answersCard).setVisibility(View.GONE);
        } else {
            buildTable();
        }

        findViewById(R.id.btnDone).setOnClickListener(v -> goHome());
        findViewById(R.id.btnRepeat).setOnClickListener(v -> {
            Intent i = new Intent(this, SetupActivity.class);
            i.putExtra(SetupActivity.EXTRA_TYPE, s.type.name());
            startActivity(i);
            finish();
        });
    }

    private void buildTable() {
        LinearLayout rows = findViewById(R.id.tableRows);
        rows.removeAllViews();
        for (int i = 0; i < s.elements.size(); i++) {
            rowIndex = i;
            Element e = s.elements.get(i);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(this, 6), 0, dp(this, 6));

            TextView num = new TextView(this);
            num.setText(String.valueOf(i + 1));
            num.setTextColor(0xFF5C6B84);
            num.setTextSize(12);
            row.addView(num, new LinearLayout.LayoutParams(dp(this, 32), LinearLayout.LayoutParams.WRAP_CONTENT));

            row.addView(elementView(e, true),
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(elementView(e, false),
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            boolean ok = s.isCorrect(i);
            TextView mark = new TextView(this);
            mark.setText(ok ? "\u2713" : "\u2717");
            mark.setTextColor(ok ? 0xFF2E9E5B : 0xFFD64545);
            mark.setTextSize(17);
            mark.setGravity(Gravity.CENTER);
            row.addView(mark, new LinearLayout.LayoutParams(dp(this, 28), LinearLayout.LayoutParams.WRAP_CONTENT));

            rows.addView(row);

            View divider = new View(this);
            divider.setBackgroundColor(0xFFE3E9F1);
            rows.addView(divider, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
        }
    }

    private View elementView(Element e, boolean original) {
        if (e.kind == Element.Kind.PICTURE) {
            String path = original ? e.picture : answerPicture();
            if (path == null) {
                return dash();
            }
            ImageView iv = new ImageView(this);
            int size = dp(this, 40);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            iv.setLayoutParams(lp);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Bitmap bmp = PictureLoader.load(this, path, size * 2);
            if (bmp != null) {
                iv.setImageBitmap(bmp);
            }
            return iv;
        }
        if (e.kind == Element.Kind.CARD) {
            TextView tv = new TextView(this);
            tv.setTextSize(16);
            tv.setGravity(Gravity.START);
            if (original) {
                styleCard(tv, e.card);
            } else {
                int card = s.choiceAnswers[currentIndex()];
                if (card >= 0) {
                    styleCard(tv, card);
                } else {
                    return dash();
                }
            }
            return tv;
        }
        String text = original ? e.text : s.answerDisplay(currentIndex());
        if (text == null) {
            return dash();
        }
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(14);
        tv.setTextColor(0xFF1F2A44);
        return tv;
    }

    // elementView() is called per row while buildTable() iterates; keep the row index.
    private int currentIndex() {
        return rowIndex;
    }

    private String answerPicture() {
        int choice = s.choiceAnswers[rowIndex];
        if (s.pictureCandidates != null && choice >= 0 && choice < s.pictureCandidates.size()) {
            return s.pictureCandidates.get(choice);
        }
        return null;
    }

    private TextView dash() {
        TextView tv = new TextView(this);
        tv.setText("\u2013");
        tv.setTextColor(0xFF5C6B84);
        tv.setTextSize(14);
        return tv;
    }
}
