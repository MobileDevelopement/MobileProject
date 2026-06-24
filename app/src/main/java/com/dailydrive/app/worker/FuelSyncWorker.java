package com.dailydrive.app.worker;
import com.dailydrive.app.util.WorkTags;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.dailydrive.app.data.local.dao.FuelDao;
import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.local.entity.FuelEntry;
import com.dailydrive.app.data.repository.FuelRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class FuelSyncWorker extends Worker {

    private static final String TAG = WorkTags.WORK_TAG_FUEL_SYNC;

    public FuelSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            FuelDao fuelDao = db.getFuelDao();
            FuelRepository fuelRepository = new FuelRepository(fuelDao, null);
            List<FuelEntry> unsyncedList = fuelRepository.getUnsyncedEntries();
            if (unsyncedList == null || unsyncedList.isEmpty()) {
                return Result.success();
            }
            List<Long> ids = new ArrayList<>();
            for (int i = 0; i < unsyncedList.size(); i++) {
                ids.add(unsyncedList.get(i).getId());
            }
            fuelRepository.markEntriesSynced(ids);
            return Result.success();
        } catch (ExecutionException | InterruptedException ee) {
            return Result.retry();
        }
    }
}
