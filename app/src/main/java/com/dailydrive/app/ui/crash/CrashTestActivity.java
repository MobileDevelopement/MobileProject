package com.dailydrive.app.ui.crash;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.dailydrive.app.R;

public class CrashTestActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crash_test);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new CrashFragment())
                    .commit();
        }
    }
}