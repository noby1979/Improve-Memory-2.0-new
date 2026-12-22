package com.sopm.improvememory;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StatisticsActivity extends BaseActivity {

    private BarChartView chart;
    private LinearLayout rows;
    private TextView empty;
    private TextView tests;
    private TextView average;
    private TextView best;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        ((TextView) findViewById(R.id.headerTitle)).setText("Statistics");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        chart = findViewById(R.id.chart);
        rows = findViewById(R.id.statsRows);
        empty = findViewById(R.id.statsEmpty);
        tests = findViewById(R.id.statTests);
        average = findViewById(R.id.statAverage);
        best = findViewById(R.id.statBest);

        TextView clear = findViewById(R.id.headerAction);
        clear.setText("Clear");
        clear.setVisibility(View.VISIBLE);
        clear.setOnClickListener(v -> confirmClear());

        load();
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
                .setTitle("Clear statistics?")
                .setMessage("All saved test results will be deleted from this device.")
                .setPositiveButton("Clear", (d, w) -> {
                    StatsRepo.clear(this);
                    load();
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void load() {
        List<StatsRepo.Entry> entries = StatsRepo.entries(this);

        tests.setText(String.valueOf(entries.size()));

        float sum = 0;
        int counted = 0;
        int bestScore = 0;
        for (StatsRepo.Entry e : entries) {
            if (!e.failed) {
                sum += e.accuracy();
                counted++;
                bestScore = Math.max(bestScore, e.accuracy());
            }
        }
        average.setText(counted > 0 ? Math.round(sum / counted) + "%" : "-");
        best.setText(entries.isEmpty() ? "-" : bestScore + "%");

        int n = Math.min(20, entries.size());
        float[] values = new float[n];
        for (int i = 0; i < n; i++) {
            StatsRepo.Entry e = entries.get(n - 1 - i);
            values[i] = e.failed ? 0f : e.accuracy() / 100f;
        }
        chart.setValues(values);

        rows.removeAllViews();
        empty.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);

        SimpleDateFormat fmt = new SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault());
        int shown = Math.min(entries.size(), 100);
        for (int i = 0; i < shown; i++) {
            StatsRepo.Entry e = entries.get(i);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(this, 8), 0, dp(this, 8));

            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);
            TextView title = new TextView(this);
            title.setText(e.type + " \u00B7 " + e.kind);
            title.setTextColor(0xFF1F2A44);
            title.setTextSize(14);
            TextView date = new TextView(this);
            date.setText(fmt.format(new Date(e.time)));
            date.setTextColor(0xFF5C6B84);
            date.setTextSize(12);
            left.addView(title);
            left.addView(date);
            row.addView(left, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            LinearLayout right = new LinearLayout(this);
            right.setOrientation(LinearLayout.VERTICAL);
            right.setGravity(Gravity.END);
            TextView score = new TextView(this);
            score.setText(e.failed ? "Failed" : e.accuracy() + "%");
            score.setTextColor(e.failed ? 0xFFD64545 : 0xFF2E9E5B);
            score.setTextSize(14);
            score.setGravity(Gravity.END);
            TextView info = new TextView(this);
            info.setText(e.correct + "/" + e.total + " \u00B7 " + formatTime(e.seconds));
            info.setTextColor(0xFF5C6B84);
            info.setTextSize(12);
            info.setGravity(Gravity.END);
            right.addView(score);
            right.addView(info);
            row.addView(right, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            rows.addView(row);

            View divider = new View(this);
            divider.setBackgroundColor(0xFFE3E9F1);
            rows.addView(divider, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
        }
    }
}
