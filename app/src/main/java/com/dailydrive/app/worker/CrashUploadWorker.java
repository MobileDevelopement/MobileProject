package com.dailydrive.app.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.BackoffPolicy;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.local.entity.CrashEvent;
import com.dailydrive.app.data.remote.api.ApiService;
import com.dailydrive.app.data.repository.CrashRepository;
import com.dailydrive.app.util.AppConstants;
import com.dailydrive.app.util.WorkDataKeys;
import com.dailydrive.app.util.WorkTags;

import java.util.List;
import java.util.concurrent.TimeUnit;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * CrashUploadWorker — Alaa
 *
 * OneTimeWorkRequest with NO network/charging constraints.
 * Emergency data must reach the server regardless of Wi-Fi or battery state.
 * Retries every 30 seconds (LINEAR backoff) up to MAX_RETRY_COUNT.
 *
 * Extends Worker (not ListenableWorker) — Room and Retrofit calls are
 * synchronous here because Worker already runs on a background thread.
 */
public class CrashUploadWorker extends Worker {

    private final CrashRepository repository;

    public CrashUploadWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);

        // Manual construction — no Hilt in Java Workers without extra setup
        AppDatabase db = AppDatabase.getInstance(context);
        ApiService api = new Retrofit.Builder()
                .baseUrl("https://api.dailydrive.app/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);

        repository = new CrashRepository(db.crashDao(), api);
    }

    @NonNull
    @Override
    public Result doWork() {
        // 1. Validate input
        long crashEventId = getInputData().getLong(WorkDataKeys.KEY_CRASH_EVENT_ID, -1L);
        if (crashEventId == -1L) return Result.failure();

        // 2. Get all pending uploads (covers reboot edge-case)
        List<CrashEvent> pending = repository.getPendingUploads();
        if (pending.isEmpty()) return Result.success();

        // 3. Upload each event
        boolean allSucceeded = true;
        for (CrashEvent event : pending) {
            boolean uploaded = repository.uploadEvent(event);
            if (uploaded) {
                repository.markUploaded(event.id);
            } else {
                allSucceeded = false;
            }
        }

        // 4. Retry or finish
        if (allSucceeded) {
            return Result.success();
        } else if (getRunAttemptCount() < AppConstants.MAX_RETRY_COUNT) {
            return Result.retry();
        } else {
            // Data safe in Room DB — next boot will re-enqueue
            return Result.failure();
        }
    }

    // ── Static enqueue helper ──────────────────────────────────────────────

    /**
     * Called by CrashDetectorService immediately after saving the CrashEvent.
     * No constraints — this is an emergency upload.
     */
    public static void enqueue(Context context, long crashEventId) {
        Data inputData = new Data.Builder()
                .putLong(WorkDataKeys.KEY_CRASH_EVENT_ID, crashEventId)
                .build();

        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(CrashUploadWorker.class)
                .setInputData(inputData)
                .addTag(WorkTags.WORK_TAG_CRASH_UPLOAD)
                // NO Constraints — emergency
                .setBackoffCriteria(
                        BackoffPolicy.LINEAR,
                        AppConstants.CRASH_RETRY_INTERVAL_SECONDS,
                        TimeUnit.SECONDS
                )
                .build();

        WorkManager.getInstance(context)
                .enqueueUniqueWork(
                        WorkTags.WORK_TAG_CRASH_UPLOAD,
                        ExistingWorkPolicy.APPEND_OR_REPLACE,
                        request
                );
    }
}
