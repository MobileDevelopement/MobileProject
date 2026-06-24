package com.dailydrive.app.util;

import android.app.NotificationManager;
import android.content.Context;

import androidx.core.app.NotificationCompat;

import com.dailydrive.app.R;

public final class ParkingNotificationHelper {

    private ParkingNotificationHelper() { }

    public static void notifyUndergroundFallback(Context context) {
        NotificationHelper.createChannels(context);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, AppConstants.CHANNEL_SYNC)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Approximate parking location saved")
                .setContentText("GPS signal weakened, so DailyDrive saved the last reliable location.")
                .setAutoCancel(true);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(AppConstants.NOTIF_ID_PARKING_APPROXIMATE, builder.build());
        }
    }

    public static void notifyParkingSaved(Context context, boolean approximate) {
        NotificationHelper.createChannels(context);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, AppConstants.CHANNEL_SYNC)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Parking location saved")
                .setContentText(approximate ? "Approximate underground fallback location saved." : "Your current car location was saved offline.")
                .setAutoCancel(true);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(AppConstants.NOTIF_ID_PARKING_SAVED, builder.build());
        }
    }
}
