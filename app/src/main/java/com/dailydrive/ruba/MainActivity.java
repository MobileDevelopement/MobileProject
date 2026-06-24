package com.dailydrive.ruba;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.dailydrive.ruba.worker.TripCollectWorker;
import com.dailydrive.ruba.worker.TripSummaryWorker;
import com.dailydrive.ruba.worker.TripReportWorker;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        OneTimeWorkRequest collectWork =
                new OneTimeWorkRequest.Builder(TripCollectWorker.class)
                        .build();

        OneTimeWorkRequest summaryWork =
                new OneTimeWorkRequest.Builder(TripSummaryWorker.class)
                        .build();

        OneTimeWorkRequest reportWork =
                new OneTimeWorkRequest.Builder(TripReportWorker.class)
                        .build();

        WorkManager.getInstance(this)
                .beginWith(collectWork)
                .then(summaryWork)
                .then(reportWork)
                .enqueue();
    }
}