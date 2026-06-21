package com.example.finalproject.utils;

import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.finalproject.worker.MaintenanceCheckWorker;

import java.util.concurrent.TimeUnit;

public class MaintenancePeriodicScheduler {

    public static void start(
            Context context
    ) {

        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(
                        MaintenanceCheckWorker.class,
                        AppConstants
                                .MAINTENANCE_CHECK_REPEAT_DAYS,
                        TimeUnit.DAYS
                )
                        .build();

        WorkManager
                .getInstance(context)
                .enqueueUniquePeriodicWork(
                        "maintenance_check",
                        ExistingPeriodicWorkPolicy.UPDATE,
                        request
                );
    }
}