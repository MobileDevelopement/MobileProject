package com.example.finalproject.utils;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.example.finalproject.worker.MaintenanceSyncWorker;

public class MaintenanceWorkHelper {

    public static void enqueueSync(
            Context context
    ) {

        Constraints constraints =
                new Constraints.Builder()
                        .setRequiredNetworkType(
                                NetworkType.UNMETERED
                        )
                        .setRequiresCharging(true)
                        .build();

        OneTimeWorkRequest request =
                new OneTimeWorkRequest.Builder(
                        MaintenanceSyncWorker.class
                )
                        .setConstraints(constraints)
                        .build();

        WorkManager
                .getInstance(context)
                .enqueue(request);
    }
}