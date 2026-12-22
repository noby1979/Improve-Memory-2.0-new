package com.sopm.improvememory;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Asks you to repeat every element, in order. */
public class RecallActivity extends BaseActivity {

    private Session s;
    private int index;

    private TextView progressText;
    private TextView promptText;
    private EditText input;
    private LinearLayout pictureGrid;
    private LinearLayout cardPicker;
    private LinearLayout suitRow;
    private LinearLayout rankGrid;
    private TextView cardPreview;

    private int selectedPicture = -1;
    private int selectedSuit = -1;
    private int selectedRank = -1;
    private View[] pictureTiles;
    private TextView[] suitChips;
    private TextView[] rankChips;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        s = Session.get();
        if (s == null || s.elements == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_recall);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        progressText = findViewById(R.id.recallProgress);
        promptText = findViewById(R.id.recallPrompt);
        input = findViewById(R.id.recallInput);
        pictureGrid = findViewById(R.id.pictureGrid);
        cardPicker = findViewById(R.id.cardPicker);
        suitRow = findViewById(R.id.suitRow);
        rankGrid = findViewById(R.id.rankGrid);
        cardPreview = findViewById(R.id.cardPreview);

        ((TextView) findViewById(R.id.headerTitle)).setText("Recall");
        findViewById(R.id.btnBack).setOnClickListener(v -> confirmLeaveTest());
        findViewById(R.id.btnRecallNext).setOnClickListener(v -> commitAndNext());
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                commitAndNext();
                return true;
            }
            return false;
        });

        buildPictureCandidates();
        buildCardPicker();
        showElement();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        confirmLeaveTest();
    }

    private void buildPictureCandidates() {
        List<String> candidates = new ArrayList<>();
        for (Element e : s.elements) {
            if (e.kind == Element.Kind.PICTURE && !candidates.contains(e.picture)) {
                candidates.add(e.picture);
            }
        }
        List<String> decoys = new ArrayList<>();
        for (String p : Modules.pictures(this)) {
            if (!candidates.contains(p)) {
                decoys.add(p);
            }
        }
        Collections.shuffle(decoys);
        int extra = Math.min(decoys.size(), Math.max(0, 12 - candidates.size()));
        candidates.addAll(decoys.subList(0, extra));
        Collections.shuffle(candidates);
        s.pictureCandidates = candidates;
    }

    private void buildCardPicker() {
        suitChips = new TextView[4];
        for (int suit = 0; suit < 4; suit++) {
            TextView tv = chip(Element.SUITS[suit], 20);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(this, 44), 1f);
            if (suit < 3) {
                lp.setMarginEnd(dp(this, 6));
            }
            tv.setLayoutParams(lp);
            final int pos = suit;
            tv.setOnClickListener(v -> {
                selectedSuit = pos;
                updateCardSelection();
            });
            suitRow.addView(tv);
            suitChips[suit] = tv;
        }

        rankChips = new TextView[13];
        LinearLayout row = null;
        for (int rank = 0; rank < 13; rank++) {
            if (rank % 7 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                if (rank > 0) {
                    rp.topMargin = dp(this, 6);
                }
                rankGrid.addView(row, rp);
            }
            TextView tv = chip(Element.RANK_NAMES[rank], 15);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(this, 40), 1f);
            if (rank != 6 && rank != 12) {
                lp.setMarginEnd(dp(this, 5));
            }
            tv.setLayoutParams(lp);
            final int pos = rank;
            tv.setOnClickListener(v -> {
                selectedRank = pos;
                updateCardSelection();
            });
            row.addView(tv);
            rankChips[rank] = tv;
        }
        // Keep the last row aligned with the first one.
        View spacer = new View(this);
        row.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
    }

    private TextView chip(String text, int sizeSp) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(sizeSp);
        tv.setGravity(Gravity.CENTER);
        tv.setBackgroundResource(R.drawable.bg_chip);
        tv.setTextColor(0xFF32599C);
        return tv;
    }

    private void updateCardSelection() {
        for (int i = 0; i < suitChips.length; i++) {
            boolean selected = i == selectedSuit;
            suitChips[i].setSelected(selected);
            int color = (i == 1 || i == 2) ? 0xFFC62828 : 0xFF212121;
            suitChips[i].setTextColor(selected ? 0xFFFFFFFF : color);
        }
        for (int i = 0; i < rankChips.length; i++) {
            boolean selected = i == selectedRank;
            rankChips[i].setSelected(selected);
            rankChips[i].setTextColor(selected ? 0xFFFFFFFF : 0xFF212121);
        }
        if (selectedSuit >= 0 && selectedRank >= 0) {
            styleCard(cardPreview, selectedSuit * 13 + selectedRank);
        } else {
            cardPreview.setText("--");
            cardPreview.setTextColor(0xFF5C6B84);
        }
    }

    private void showElement() {
        Element e = s.elements.get(index);
        int n = s.elements.size();

        progressText.setText("Element " + (index + 1) + " of " + n);
        ((Button) findViewById(R.id.btnRecallNext)).setText(index == n - 1 ? "Finish" : getString(R.string.next));

        selectedPicture = -1;
        selectedSuit = -1;
        selectedRank = -1;
        input.setVisibility(View.GONE);
        pictureGrid.setVisibility(View.GONE);
        cardPicker.setVisibility(View.GONE);

        if (e.kind == Element.Kind.PICTURE) {
            promptText.setText("Select the picture you saw at this position.");
            buildPictureTiles();
            pictureGrid.setVisibility(View.VISIBLE);
        } else if (e.kind == Element.Kind.CARD) {
            promptText.setText("Select the card you saw at this position.");
            updateCardSelection();
            cardPicker.setVisibility(View.VISIBLE);
        } else {
            promptText.setText("Type the element you saw at this position.");
            input.setText("");
            input.setVisibility(View.VISIBLE);
            input.requestFocus();
        }
    }

    private void buildPictureTiles() {
        pictureGrid.removeAllViews();
        List<String> candidates = s.pictureCandidates;
        pictureTiles = new View[candidates.size()];
        int cols = 4;
        int size = dp(this, 70);
        LinearLayout row = null;
        for (int i = 0; i < candidates.size(); i++) {
            if (i % cols == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                if (i > 0) {
                    rp.topMargin = dp(this, 6);
                }
                pictureGrid.addView(row, rp);
            }
            ImageView iv = new ImageView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMarginEnd(dp(this, 6));
            iv.setLayoutParams(lp);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setBackgroundResource(R.drawable.bg_pic_option);
            int pad = dp(this, 4);
            iv.setPadding(pad, pad, pad, pad);
            Bitmap bmp = PictureLoader.load(this, candidates.get(i), size * 2);
            if (bmp != null) {
                iv.setImageBitmap(bmp);
            }
            final int pos = i;
            iv.setOnClickListener(v -> {
                if (selectedPicture >= 0 && selectedPicture < pictureTiles.length) {
                    pictureTiles[selectedPicture].setSelected(false);
                }
                selectedPicture = pos;
                pictureTiles[pos].setSelected(true);
            });
            row.addView(iv);
            pictureTiles[i] = iv;
        }
    }

    private void commitAndNext() {
        Element e = s.elements.get(index);
        if (e.kind == Element.Kind.PICTURE) {
            if (selectedPicture < 0) {
                Toast.makeText(this, "Select a picture first.", Toast.LENGTH_SHORT).show();
                return;
            }
            s.choiceAnswers[index] = selectedPicture;
        } else if (e.kind == Element.Kind.CARD) {
            if (selectedSuit < 0 || selectedRank < 0) {
                Toast.makeText(this, "Select a suit and a rank first.", Toast.LENGTH_SHORT).show();
                return;
            }
            s.choiceAnswers[index] = selectedSuit * 13 + selectedRank;
        } else {
            s.textAnswers[index] = input.getText().toString();
        }
        index++;
        if (index >= s.elements.size()) {
            finishRecall();
        } else {
            showElement();
        }
    }

    private void finishRecall() {
        s.endMillis = System.currentTimeMillis();
        int correct = s.correctCount();
        int total = s.elements.size();
        new AlertDialog.Builder(this)
                .setTitle("Test complete")
                .setMessage("Correct answers: " + correct + " of " + total
                        + " (" + Math.round(correct * 100f / total) + "%)")
                .setCancelable(false)
                .setPositiveButton(getString(R.string.ok), (d, w) -> {
                    startActivity(new Intent(this, ResultsActivity.class));
                    finish();
                })
                .show();
    }
}
