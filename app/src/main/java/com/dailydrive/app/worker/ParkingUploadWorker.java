package com.dailydrive.app.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.local.entity.ParkingEntry;
import com.dailydrive.app.data.remote.api.ApiService;
import com.dailydrive.app.data.repository.ParkingRepository;
import com.dailydrive.app.util.WorkTags;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ParkingUploadWorker extends Worker {

    public ParkingUploadWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        ApiService api = new Retrofit.Builder()
                .baseUrl("https://api.dailydrive.app/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);

        ParkingRepository repository = new ParkingRepository(db.parkingDao(), api);
        List<ParkingEntry> pending = repository.getUnsyncedEntries();
        if (pending == null || pending.isEmpty()) {
            return Result.success();
        }

        List<Long> syncedIds = new ArrayList<>();
        for (ParkingEntry entry : pending) {
            if (repository.uploadEntry(entry)) {
                syncedIds.add(entry.getId());
            }
        }

        if (!syncedIds.isEmpty()) {
            repository.markEntriesSynced(syncedIds);
        }

        return syncedIds.size() == pending.size() ? Result.success() : Result.retry();
    }

    public static void enqueue(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.UNMETERED)
                .setRequiresCharging(true)
                .build();

        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(ParkingUploadWorker.class)
                .setConstraints(constraints)
                .addTag(WorkTags.WORK_TAG_PARKING_LOG)
                .build();

        WorkManager.getInstance(context).enqueueUniqueWork(
                "parking_upload",
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                request
        );
    }
}
