package com.dailydrive.app.worker;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.work.Constraints;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.local.entity.ParkingEntry;
import com.dailydrive.app.data.repository.ParkingRepository;
import com.dailydrive.app.util.AppConstants;
import com.dailydrive.app.util.ParkingLocationMemory;
import com.dailydrive.app.util.ParkingNotificationHelper;
import com.dailydrive.app.util.WorkTags;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.Tasks;

import java.util.concurrent.TimeUnit;

public class ParkingLogWorker extends Worker {

    public ParkingLogWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        if (!hasLocationPermission(context)) {
            return Result.failure();
        }

        Location location = getBestLocation(context);
        boolean approximate = false;
        double latitude;
        double longitude;
        float accuracy;

        if (location != null && (!location.hasAccuracy() || location.getAccuracy() <= AppConstants.GPS_WEAK_ACCURACY_THRESHOLD_M)) {
            ParkingLocationMemory.rememberIfStrong(context, location);
            latitude = location.getLatitude();
            longitude = location.getLongitude();
            accuracy = location.hasAccuracy() ? location.getAccuracy() : 0f;
        } else {
            ParkingLocationMemory.Snapshot snapshot = ParkingLocationMemory.getLastStrongLocation(context);
            if (snapshot == null && location != null) {
                snapshot = new ParkingLocationMemory.Snapshot(
                        location.getLatitude(),
                        location.getLongitude(),
                        location.hasAccuracy() ? location.getAccuracy() : AppConstants.GPS_WEAK_ACCURACY_THRESHOLD_M,
                        System.currentTimeMillis()
                );
            }
            if (snapshot == null) {
                return Result.retry();
            }
            latitude = snapshot.latitude;
            longitude = snapshot.longitude;
            accuracy = snapshot.accuracyMeters;
            approximate = true;
            ParkingNotificationHelper.notifyUndergroundFallback(context);
        }

        ParkingEntry entry = new ParkingEntry(latitude, longitude, accuracy, approximate,
                System.currentTimeMillis(), false, null);

        AppDatabase db = AppDatabase.getInstance(context);
        ParkingRepository repository = new ParkingRepository(db.parkingDao(), null);
        repository.saveEntryBlocking(entry);

        ParkingNotificationHelper.notifyParkingSaved(context, approximate);
        ParkingUploadWorker.enqueue(context);
        return Result.success();
    }

    private boolean hasLocationPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private Location getBestLocation(Context context) {
        try {
            FusedLocationProviderClient client = LocationServices.getFusedLocationProviderClient(context);
            return Tasks.await(client.getLastLocation(), 12, TimeUnit.SECONDS);
        } catch (Exception e) {
            return null;
        }
    }

    public static void enqueue(Context context) {
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(ParkingLogWorker.class)
                .addTag(WorkTags.WORK_TAG_PARKING_LOG)
                .build();

        WorkManager.getInstance(context).enqueueUniqueWork(
                WorkTags.WORK_TAG_PARKING_LOG,
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                request
        );
    }
}
