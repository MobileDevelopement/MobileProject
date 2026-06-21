package com.example.finalproject.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

/**
 * OneTimeWorkRequest — pushes a single MaintenanceReminder's current
 * state (e.g. isCompleted, currentKm) to the server.
 *
 * Triggered either by:
 *  - MaintenanceAlarmReceiver, right after a DATE_BASED alarm fires, or
 *  - MaintenanceViewModel, right after the user marks a reminder complete.
 *
 * Constraints are applied at enqueue time by the caller; this worker
 * itself remains constraint-agnostic and simply performs the upload.
 */

public class MaintenanceSyncWorker
        extends Worker {

    public MaintenanceSyncWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params
    ) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        // upload data to server later

        return Result.success();
    }
}
