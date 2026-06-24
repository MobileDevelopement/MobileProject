package com.dailydrive.app.util;

import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.dailydrive.app.worker.MaintenanceCheckWorker;

import java.util.concurrent.TimeUnit;

public class MaintenancePeriodicScheduler {

    public static void start(Context context) {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                MaintenanceCheckWorker.class,
                AppConstants.MAINTENANCE_CHECK_REPEAT_DAYS,
                TimeUnit.DAYS
        ).addTag(WorkTags.WORK_TAG_MAINTENANCE).build();

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WorkTags.WORK_TAG_MAINTENANCE,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
        );
    }
}
