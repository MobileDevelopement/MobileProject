package com.dailydrive.app.ui.crash;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.dailydrive.app.R;
import com.dailydrive.app.service.CrashDetectorService;

public class CrashConfirmationActivity extends AppCompatActivity {

    private TextView tvCountdown;
    private TextView tvCrashPeak;
    private Button btnImOk;

    private CountDownTimer countDownTimer;

    private float peakG;
    private double latitude;
    private double longitude;
    private boolean hasLatitude;
    private boolean hasLongitude;
    private long detectedAtMillis;

    private boolean userResponded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crash_confirmation);

        bindViews();
        readIntentData();
        setupUi();
        startCountdown();
    }

    private void bindViews() {
        tvCountdown = findViewById(R.id.tvCountdown);
        tvCrashPeak = findViewById(R.id.tvCrashPeak);
        btnImOk = findViewById(R.id.btnImOk);
    }

    private void readIntentData() {
        Intent intent = getIntent();

        peakG = intent.getFloatExtra(CrashDetectorService.EXTRA_PEAK_G, 0f);
        latitude = intent.getDoubleExtra(CrashDetectorService.EXTRA_LATITUDE, 0);
        longitude = intent.getDoubleExtra(CrashDetectorService.EXTRA_LONGITUDE, 0);
        hasLatitude = intent.getBooleanExtra(CrashDetectorService.EXTRA_HAS_LATITUDE, false);
        hasLongitude = intent.getBooleanExtra(CrashDetectorService.EXTRA_HAS_LONGITUDE, false);
        detectedAtMillis = intent.getLongExtra(
                CrashDetectorService.EXTRA_DETECTED_AT,
                System.currentTimeMillis()
        );
    }

    private void setupUi() {
        tvCrashPeak.setText(String.format("Detected impact: %.2f G", peakG));

        btnImOk.setOnClickListener(v -> {
            userResponded = true;
            cancelTimer();

            Intent serviceIntent = new Intent(this, CrashDetectorService.class);
            serviceIntent.setAction(CrashDetectorService.ACTION_CANCEL_PENDING_CRASH);
            startService(serviceIntent);

            finish();
        });
    }

    private void startCountdown() {
        countDownTimer = new CountDownTimer(20_000, 1_000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                tvCountdown.setText(seconds + " seconds remaining");
            }

            @Override
            public void onFinish() {
                if (!userResponded) {
                    Intent serviceIntent = new Intent(
                            CrashConfirmationActivity.this,
                            CrashDetectorService.class
                    );
                    serviceIntent.setAction(CrashDetectorService.ACTION_CONFIRM_PENDING_CRASH);
                    serviceIntent.putExtra(CrashDetectorService.EXTRA_PEAK_G, peakG);
                    serviceIntent.putExtra(CrashDetectorService.EXTRA_LATITUDE, latitude);
                    serviceIntent.putExtra(CrashDetectorService.EXTRA_LONGITUDE, longitude);
                    serviceIntent.putExtra(CrashDetectorService.EXTRA_HAS_LATITUDE, hasLatitude);
                    serviceIntent.putExtra(CrashDetectorService.EXTRA_HAS_LONGITUDE, hasLongitude);
                    serviceIntent.putExtra(CrashDetectorService.EXTRA_DETECTED_AT, detectedAtMillis);
                    startService(serviceIntent);

                    finish();
                }
            }
        };

        countDownTimer.start();
    }

    private void cancelTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    @Override
    protected void onDestroy() {
        cancelTimer();
        super.onDestroy();
    }
}