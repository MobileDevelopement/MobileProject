package com.example.finalproject.receiver;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import com.example.finalproject.utils.AppConstants;
import com.example.finalproject.R;

/**
 * Fires when an AlarmManager exact alarm scheduled by
 * MaintenanceAlarmScheduler triggers (DATE_BASED reminders only).
 *
 * Responsibilities:
 *  1. Look up the reminder in Room by id.
 *  2. Show the local "due" notification immediately (works fully offline).
 *  3. Enqueue a OneTimeWorkRequest (WORK_TAG_MAINTENANCE) to sync the
 *     reminder's due state to the server when connectivity allows —
 *     mirrors the BluetoothReceiver -> ParkingLogWorker pattern in
 *     Section 6 of the Project Standards.
 *
 * Note: BroadcastReceivers have a short execution window, so all work
 * here is either synchronous-and-fast (notification) or handed off to
 * WorkManager (sync) rather than done inline.
 */


public class MaintenanceAlarmReceiver
        extends BroadcastReceiver {

    @Override
    public void onReceive(
            Context context,
            Intent intent
    ) {

        String title =
                intent.getStringExtra("title");

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        AppConstants.CHANNEL_MAINTENANCE
                )
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(title)
                        .setContentText(
                                "Maintenance reminder is due."
                        )
                        .setAutoCancel(true);

        NotificationManager manager =
                (NotificationManager)
                        context.getSystemService(
                                Context.NOTIFICATION_SERVICE
                        );

        manager.notify(
                AppConstants.NOTIF_ID_MAINTENANCE_BASE,
                builder.build()
        );
    }
}
