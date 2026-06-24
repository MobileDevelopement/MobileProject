package com.dailydrive.app.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

public final class NotificationHelper {

    private NotificationHelper() { }

    public static void createChannels(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return;

        manager.createNotificationChannel(new NotificationChannel(
                AppConstants.CHANNEL_MAINTENANCE,
                "Maintenance",
                NotificationManager.IMPORTANCE_HIGH
        ));

        manager.createNotificationChannel(new NotificationChannel(
                AppConstants.CHANNEL_SYNC,
                "DailyDrive Sync",
                NotificationManager.IMPORTANCE_DEFAULT
        ));

        manager.createNotificationChannel(new NotificationChannel(
                AppConstants.CHANNEL_GEOFENCE,
                "Parking Proximity",
                NotificationManager.IMPORTANCE_DEFAULT
        ));

        manager.createNotificationChannel(new NotificationChannel(
                AppConstants.CHANNEL_CRASH_DETECTOR,
                "Crash Detector",
                NotificationManager.IMPORTANCE_HIGH
        ));
    }
}
