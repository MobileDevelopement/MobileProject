package com.dailydrive.app.worker;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;

import androidx.annotation.NonNull;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.local.entity.ParkingEntry;
import com.dailydrive.app.data.repository.ParkingRepository;
import com.dailydrive.app.util.AppConstants;
import com.dailydrive.app.util.WorkTags;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class SmartParkingWorker extends Worker {

    public SmartParkingWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        ParkingRepository repository = new ParkingRepository(db.parkingDao(), null);
        List<ParkingEntry> entries = repository.getAllEntriesBlocking();
        if (entries == null || entries.size() < AppConstants.SMART_PARKING_MIN_VISITS) {
            return Result.success();
        }

        List<Cluster> clusters = buildClusters(entries);
        Collections.sort(clusters, (a, b) -> Integer.compare(b.entries.size(), a.entries.size()));

        int labelIndex = 0;
        for (Cluster cluster : clusters) {
            if (cluster.entries.size() < AppConstants.SMART_PARKING_MIN_VISITS) continue;

            String label = inferLabel(cluster, labelIndex);
            List<Long> ids = new ArrayList<>();
            for (ParkingEntry entry : cluster.entries) {
                ids.add(entry.getId());
            }
            repository.updateLabel(ids, label);
            labelIndex++;
        }

        return Result.success();
    }

    private List<Cluster> buildClusters(List<ParkingEntry> entries) {
        List<Cluster> clusters = new ArrayList<>();
        for (ParkingEntry entry : entries) {
            Cluster matched = null;
            for (Cluster cluster : clusters) {
                float[] distance = new float[1];
                Location.distanceBetween(entry.getLatitude(), entry.getLongitude(), cluster.latitude, cluster.longitude, distance);
                if (distance[0] <= AppConstants.SMART_PARKING_CLUSTER_RADIUS_M) {
                    matched = cluster;
                    break;
                }
            }

            if (matched == null) {
                matched = new Cluster(entry.getLatitude(), entry.getLongitude());
                clusters.add(matched);
            }
            matched.add(entry);
        }
        return clusters;
    }

    private String inferLabel(Cluster cluster, int index) {
        String addressText = reverseGeocode(cluster.latitude, cluster.longitude).toLowerCase(Locale.US);
        if (addressText.contains("mall") || addressText.contains("center") || addressText.contains("centre")) return "Mall";
        if (addressText.contains("university") || addressText.contains("school") || addressText.contains("office") || addressText.contains("business")) return "Work";
        if (index == 0) return "Home";
        if (index == 1) return "Work";
        if (index == 2) return "Mall";
        return "Frequent Place " + (index + 1);
    }

    private String reverseGeocode(double latitude, double longitude) {
        try {
            Geocoder geocoder = new Geocoder(getApplicationContext(), Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                StringBuilder builder = new StringBuilder();
                for (int i = 0; i <= address.getMaxAddressLineIndex(); i++) {
                    builder.append(address.getAddressLine(i)).append(' ');
                }
                return builder.toString();
            }
        } catch (IOException | IllegalArgumentException ignored) { }
        return "";
    }

    public static void schedulePeriodic(Context context) {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                SmartParkingWorker.class,
                AppConstants.SMART_PARKING_REPEAT_DAYS,
                TimeUnit.DAYS
        ).addTag(WorkTags.WORK_TAG_SMART_PARKING).build();

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WorkTags.WORK_TAG_SMART_PARKING,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
        );
    }

    private static class Cluster {
        double latitude;
        double longitude;
        final List<ParkingEntry> entries = new ArrayList<>();

        Cluster(double latitude, double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }

        void add(ParkingEntry entry) {
            entries.add(entry);
            double latSum = 0;
            double lonSum = 0;
            for (ParkingEntry e : entries) {
                latSum += e.getLatitude();
                lonSum += e.getLongitude();
            }
            latitude = latSum / entries.size();
            longitude = lonSum / entries.size();
        }
    }
}
