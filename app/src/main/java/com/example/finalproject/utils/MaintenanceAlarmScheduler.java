package com.example.finalproject.utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.example.finalproject.receiver.MaintenanceAlarmReceiver;
import com.example.finalproject.entity.MaintenanceReminder;

/**
 * Schedules and cancels exact AlarmManager alarms for DATE_BASED
 * MaintenanceReminder entries (e.g. "annual inspection due").
 *
 * KM_BASED reminders are NOT scheduled here — those are picked up by
 * the weekly MaintenanceCheckWorker (PeriodicWorkRequest) instead.
 *
 * Request code = ALARM_REQUEST_CODE_MAINTENANCE_BASE + reminder.id,
 * so each reminder maps to a unique, independently cancellable alarm.
 */


public class MaintenanceAlarmScheduler {

    public static void scheduleAlarm(
            Context context,
            MaintenanceReminder reminder
    ) {

        if (reminder.getDueDateMillis() == null)
            return;

        AlarmManager alarmManager =
                (AlarmManager)
                        context.getSystemService(
                                Context.ALARM_SERVICE
                        );

        Intent intent =
                new Intent(
                        context,
                        MaintenanceAlarmReceiver.class
                );

        intent.putExtra(
                "title",
                reminder.getTitle()
        );

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        context,
                        AppConstants
                                .ALARM_REQUEST_CODE_MAINTENANCE_BASE
                                + reminder.getId(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                reminder.getDueDateMillis(),
                pendingIntent
        );
    }
}