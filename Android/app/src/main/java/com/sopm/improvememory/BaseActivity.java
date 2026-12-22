package com.sopm.improvememory;

import android.content.Context;
import android.content.Intent;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/** Small shared helpers. */
public abstract class BaseActivity extends AppCompatActivity {

    protected void goHome() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
        finish();
    }

    protected void confirmLeaveTest() {
        new AlertDialog.Builder(this)
                .setTitle("Leave the test?")
                .setMessage("Your progress will be lost.")
                .setPositiveButton("Leave", (d, w) -> goHome())
                .setNegativeButton("Stay", null)
                .show();
    }

    protected static int dp(Context c, float value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    protected static void selectChips(TextView[] chips, int selected) {
        for (int i = 0; i < chips.length; i++) {
            chips[i].setSelected(i == selected);
            chips[i].setTextColor(i == selected ? 0xFFFFFFFF : 0xFF32599C);
        }
    }

    protected static String formatTime(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    protected static String formatClock(long milliseconds) {
        int sec = (int) Math.max(0, (milliseconds + 999) / 1000);
        return String.format("%d:%02d", sec / 60, sec % 60);
    }

    /** Sets a playing card label ("A♠") with the right colour. */
    protected static void styleCard(TextView tv, int card) {
        Element e = Element.card(card);
        tv.setText(e.cardRank() + e.cardSuit());
        tv.setTextColor(e.isRedCard() ? 0xFFC62828 : 0xFF212121);
    }
}
