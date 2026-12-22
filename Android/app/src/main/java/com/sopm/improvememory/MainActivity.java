package com.sopm.improvememory;

import android.content.Intent;
import android.os.Bundle;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindTest(R.id.btnIntro, TestType.INTRO);
        bindTest(R.id.btnTraining, TestType.TRAINING);
        bindTest(R.id.btnExam, TestType.EXAM);
        bindTest(R.id.btnCards, TestType.CARDS);

        findViewById(R.id.btnStatistics).setOnClickListener(v ->
                startActivity(new Intent(this, StatisticsActivity.class)));
        findViewById(R.id.btnOptions).setOnClickListener(v ->
                startActivity(new Intent(this, OptionsActivity.class)));
        findViewById(R.id.btnHelp).setOnClickListener(v ->
                startActivity(new Intent(this, HelpActivity.class)));
    }

    private void bindTest(int viewId, TestType type) {
        findViewById(viewId).setOnClickListener(v -> {
            Intent i = new Intent(this, SetupActivity.class);
            i.putExtra(SetupActivity.EXTRA_TYPE, type.name());
            startActivity(i);
        });
    }
}
