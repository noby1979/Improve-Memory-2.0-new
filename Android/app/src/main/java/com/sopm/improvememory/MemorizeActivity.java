package com.sopm.improvememory;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

/** Shows the elements one by one; the heart of every test. */
public class MemorizeActivity extends BaseActivity {

    private static final int EXAM_LIMIT_SECONDS = 120;

    private Session s;
    private int index;
    private CountDownTimer elementTimer;
    private CountDownTimer examTimer;
    private long elementRemainingMs = -1;
    private long elementTotalMs = 1;
    private long examRemainingMs = -1;
    private boolean paused;
    private boolean advancing;
    private boolean finishing;

    private TextView serialText;
    private TextView elementText;
    private TextView cardText;
    private ImageView elementImage;
    private ProgressBar progress;
    private TimerRingView ring;
    private Button btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        s = Session.get();
        if (s == null || s.elements == null || s.elements.isEmpty()) {
            finish();
            return;
        }
        setContentView(R.layout.activity_memorize);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        serialText = findViewById(R.id.serialText);
        elementText = findViewById(R.id.elementText);
        elementImage = findViewById(R.id.elementImage);
        cardText = findViewById(R.id.cardText);
        progress = findViewById(R.id.progress);
        ring = findViewById(R.id.timerRing);
        btnNext = findViewById(R.id.btnNext);

        ((TextView) findViewById(R.id.headerTitle)).setText(s.type.label());
        findViewById(R.id.btnBack).setOnClickListener(v -> confirmLeaveTest());
        btnNext.setOnClickListener(v -> advance());

        s.startMillis = System.currentTimeMillis();
        progress.setMax(s.elements.size());

        if (s.type == TestType.EXAM) {
            startExamClock();
        }
        showElement();
    }

    @Override
    protected void onDestroy() {
        cancelTimers();
        super.onDestroy();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        confirmLeaveTest();
    }

    @Override
    protected void onPause() {
        super.onPause();
        paused = true;
        if (elementTimer != null) {
            elementTimer.cancel();
            elementTimer = null;
        }
        if (examTimer != null) {
            examTimer.cancel();
            examTimer = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!paused) {
            return;
        }
        paused = false;
        if (finishing) {
            return;
        }
        if (s.type == TestType.EXAM) {
            if (examRemainingMs > 0) {
                runExamClock();
            }
        } else if (elementRemainingMs > 0) {
            runElementTimer(elementRemainingMs);
        }
    }

    private void cancelTimers() {
        if (elementTimer != null) {
            elementTimer.cancel();
            elementTimer = null;
        }
        if (examTimer != null) {
            examTimer.cancel();
            examTimer = null;
        }
    }

    private void showElement() {
        Element e = s.elements.get(index);
        int n = s.elements.size();

        if (s.type == TestType.CARDS) {
            serialText.setText("Card " + (index + 1) + " of " + n);
        } else if (s.settings.showSerial) {
            serialText.setText((index + 1) + " of " + n);
        } else {
            serialText.setText("");
        }

        progress.setProgress(index + 1);
        btnNext.setText(index == n - 1 ? "Continue" : getString(R.string.next));

        elementText.setVisibility(View.GONE);
        elementImage.setVisibility(View.GONE);
        cardText.setVisibility(View.GONE);

        if (e.kind == Element.Kind.PICTURE) {
            elementImage.setImageBitmap(PictureLoader.load(this, e.picture, 640));
            elementImage.setVisibility(View.VISIBLE);
        } else if (e.kind == Element.Kind.CARD) {
            styleCard(cardText, e.card);
            cardText.setVisibility(View.VISIBLE);
        } else {
            elementText.setText(e.text);
            elementText.setVisibility(View.VISIBLE);
        }

        if (s.type != TestType.EXAM) {
            startElementTimer();
        }
        advancing = false;
    }

    private void startElementTimer() {
        if (elementTimer != null) {
            elementTimer.cancel();
            elementTimer = null;
        }
        int seconds = s.settings.timer;
        elementRemainingMs = -1;
        if (seconds <= 0) {
            ring.setTimer(1f, "\u221E");
            return;
        }
        elementTotalMs = seconds * 1000L;
        runElementTimer(elementTotalMs);
    }

    private void runElementTimer(final long remaining) {
        elementRemainingMs = remaining;
        elementTimer = new CountDownTimer(remaining, 100) {
            @Override
            public void onTick(long ms) {
                elementRemainingMs = ms;
                ring.setTimer(ms / (float) elementTotalMs, String.valueOf((ms + 999) / 1000));
            }

            @Override
            public void onFinish() {
                elementRemainingMs = -1;
                ring.setTimer(0f, "0");
                advance();
            }
        }.start();
    }

    private void startExamClock() {
        examRemainingMs = EXAM_LIMIT_SECONDS * 1000L;
        runExamClock();
    }

    private void runExamClock() {
        final long totalMs = EXAM_LIMIT_SECONDS * 1000L;
        examTimer = new CountDownTimer(examRemainingMs, 250) {
            @Override
            public void onTick(long ms) {
                examRemainingMs = ms;
                ring.setTimer(ms / (float) totalMs, formatClock(ms));
                ring.setRingColor(ms < 15000 ? 0xFFD64545 : 0xFF32599C);
            }

            @Override
            public void onFinish() {
                examRemainingMs = -1;
                ring.setTimer(0f, "0:00");
                failExam();
            }
        }.start();
    }

    private void advance() {
        if (advancing || finishing) {
            return;
        }
        advancing = true;
        if (elementTimer != null) {
            elementTimer.cancel();
            elementTimer = null;
        }
        index++;
        if (index >= s.elements.size()) {
            finishMemorization();
        } else {
            showElement();
        }
    }

    private void finishMemorization() {
        finishing = true;
        cancelTimers();
        boolean exercises = s.type == TestType.INTRO || s.type == TestType.CARDS || s.settings.exercises;
        if (exercises) {
            startActivity(new Intent(this, MathActivity.class));
        } else {
            s.recallStartMillis = System.currentTimeMillis();
            startActivity(new Intent(this, RecallActivity.class));
        }
        finish();
    }

    private void failExam() {
        if (finishing) {
            return;
        }
        finishing = true;
        cancelTimers();
        s.failed = true;
        s.endMillis = System.currentTimeMillis();
        StatsRepo.add(this, s);
        s.saved = true;
        startActivity(new Intent(this, ResultsActivity.class));
        finish();
    }
}
