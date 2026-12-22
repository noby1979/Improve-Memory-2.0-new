package com.sopm.improvememory;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import java.util.Random;

/** A few arithmetic problems that distract you before recalling the elements. */
public class MathActivity extends BaseActivity {

    private static final int PROBLEMS = 3;

    private final Random random = new Random();
    private int solved;
    private int a;
    private int b;
    private int op; // 0 = +, 1 = -, 2 = *
    private int expected;
    private boolean locked;

    private TextView progressText;
    private TextView equation;
    private TextView hint;
    private EditText input;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_math);

        ((TextView) findViewById(R.id.headerTitle)).setText("Exercises");
        findViewById(R.id.btnBack).setOnClickListener(v -> confirmLeaveTest());

        progressText = findViewById(R.id.mathProgress);
        equation = findViewById(R.id.mathEquation);
        hint = findViewById(R.id.mathHint);
        input = findViewById(R.id.mathAnswer);

        findViewById(R.id.btnMathOk).setOnClickListener(v -> check());
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                check();
                return true;
            }
            return false;
        });

        nextProblem();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        confirmLeaveTest();
    }

    private void nextProblem() {
        locked = false;
        if (solved >= PROBLEMS) {
            startActivity(new Intent(this, RecallActivity.class));
            finish();
            return;
        }
        a = 2 + random.nextInt(11);
        b = 2 + random.nextInt(11);
        op = random.nextInt(3);
        if (op == 1 && b > a) {
            int t = a;
            a = b;
            b = t;
        }
        expected = op == 0 ? a + b : op == 1 ? a - b : a * b;
        String sign = op == 0 ? "+" : op == 1 ? "\u2212" : "\u00D7";

        progressText.setText("Problem " + (solved + 1) + " of " + PROBLEMS);
        equation.setText(a + " " + sign + " " + b + " = ?");
        hint.setText("");
        input.setText("");
        input.setTextColor(0xFF1F2A44);
    }

    private void check() {
        if (locked) {
            return;
        }
        int value;
        try {
            value = Integer.parseInt(input.getText().toString().trim());
        } catch (NumberFormatException e) {
            hint.setText("Enter a number.");
            return;
        }
        if (value == expected) {
            locked = true;
            solved++;
            input.setTextColor(0xFF2E9E5B);
            hint.setText("Correct!");
            input.postDelayed(this::nextProblem, 350);
        } else {
            input.setTextColor(0xFFD64545);
            hint.setText("That is not correct - try again.");
        }
    }
}
