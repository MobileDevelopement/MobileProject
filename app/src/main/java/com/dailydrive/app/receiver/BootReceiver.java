package com.dailydrive.app.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.local.entity.MaintenanceReminder;
import com.dailydrive.app.data.local.entity.ReminderType;
import com.dailydrive.app.util.MaintenanceAlarmScheduler;
import com.dailydrive.app.util.MaintenancePeriodicScheduler;
import com.dailydrive.app.util.NotificationHelper;
import com.dailydrive.app.util.TripSaverManager;
import com.dailydrive.app.worker.CrashUploadWorker;
import com.dailydrive.app.worker.ParkingUploadWorker;
import com.dailydrive.app.worker.SmartParkingWorker;

import java.util.List;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;

        NotificationHelper.createChannels(context);
        SmartParkingWorker.schedulePeriodic(context);
        ParkingUploadWorker.enqueue(context);
        MaintenancePeriodicScheduler.start(context);
        CrashUploadWorker.enqueue(context, 0L);
        TripSaverManager.evaluateAndApply(context);


        rescheduleDateReminders(context);
    }

    private void rescheduleDateReminders(Context context) {
        final Context appContext = context.getApplicationContext();
        final PendingResult pending = goAsync();
        Runnable task = new Runnable() {
            @Override
            public void run() {
                try {
                    AppDatabase db = AppDatabase.getInstance(appContext);
                    List<MaintenanceReminder> reminders = db.maintenanceDao().getActiveReminders();
                    long now = System.currentTimeMillis();
                    for (MaintenanceReminder reminder : reminders) {
                        if (reminder.getType() == ReminderType.DATE_BASED
                                && reminder.getDueDateMillis() != null
                                && reminder.getDueDateMillis() > now) {
                            MaintenanceAlarmScheduler.scheduleAlarm(appContext, reminder);
                        }
                    }
                } finally {
                    pending.finish();
                }
            }
        };
        Thread thread = new Thread(task);
        thread.start();
    }
}
