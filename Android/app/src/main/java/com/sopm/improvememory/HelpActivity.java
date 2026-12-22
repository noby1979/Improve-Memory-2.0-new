package com.sopm.improvememory;

import android.os.Bundle;
import android.widget.TextView;

public class HelpActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        ((TextView) findViewById(R.id.headerTitle)).setText("Help");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.helpVersion)).setText("Version 2.0 \u00B7 Android edition");
    }
}
