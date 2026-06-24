package com.dailydrive.app.ui.crash;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.dailydrive.app.R;
import com.dailydrive.app.util.InsetsUtil;

public class CrashTestActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crash_test);

        InsetsUtil.applyTopInset(findViewById(R.id.headerBar));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new CrashFragment())
                    .commit();
        }
    }
}
