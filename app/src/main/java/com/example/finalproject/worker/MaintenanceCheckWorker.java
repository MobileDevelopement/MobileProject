package com.example.finalproject.worker;

import android.app.NotificationManager;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.finalproject.utils.AppConstants;
import com.example.finalproject.database.AppDatabase;
import com.example.finalproject.dao.MaintenanceDao;
import com.example.finalproject.entity.MaintenanceReminder;
import com.example.finalproject.entity.ReminderType;
import com.example.finalproject.R;

import java.util.List;

/**
 * PeriodicWorkRequest — runs every 7 days (Section 4.3).
 * Scans all active KM_BASED reminders in Room and fires a local
 * notification for any reminder whose currentKm has reached or
 * passed dueKm. DATE_BASED reminders are NOT handled here — those
 * are exact alarms scheduled separately via AlarmManager
 * (see MaintenanceAlarmScheduler / MaintenanceAlarmReceiver).
 *
 * Constraints: none specified beyond the 7-day periodic interval —
 * this is a lightweight local DB read + notification, not a network call.
 */


public class MaintenanceCheckWorker extends Worker {

    public MaintenanceCheckWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params
    ) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        AppDatabase db =
                AppDatabase.getInstance(
                        getApplicationContext()
                );

        MaintenanceDao dao =
                db.maintenanceDao();

        List<MaintenanceReminder> reminders =
                dao.getActiveReminders();

        for (MaintenanceReminder reminder : reminders) {

            if (reminder.getType()
                    == ReminderType.KM_BASED) {

                if (reminder.getDueKm() != null &&
                        reminder.getCurrentKm()
                                >= reminder.getDueKm()) {

                    showNotification(reminder);
                }
            }
        }

        return Result.success();
    }

    private void showNotification(
            MaintenanceReminder reminder
    ) {

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        getApplicationContext(),
                        AppConstants.CHANNEL_MAINTENANCE
                )
                        .setSmallIcon(
                                R.mipmap.ic_launcher
                        )
                        .setContentTitle(
                                reminder.getTitle()
                        )
                        .setContentText(
                                "Maintenance required."
                        )
                        .setAutoCancel(true);

        NotificationManager manager =
                (NotificationManager)
                        getApplicationContext()
                                .getSystemService(
                                        Context.NOTIFICATION_SERVICE
                                );

        manager.notify(
                AppConstants.NOTIF_ID_MAINTENANCE_BASE
                        + reminder.getId(),
                builder.build()
        );
    }
}