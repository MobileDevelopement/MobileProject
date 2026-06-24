package com.dailydrive.app.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import com.dailydrive.app.data.local.entity.MaintenanceReminder;
import com.dailydrive.app.receiver.MaintenanceAlarmReceiver;


public final class MaintenanceAlarmScheduler {

    private MaintenanceAlarmScheduler() { }


    public static boolean scheduleAlarm(Context context, MaintenanceReminder reminder) {
        if (reminder.getDueDateMillis() == null) {
            return true;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return false;
        }

        Intent intent = new Intent(context, MaintenanceAlarmReceiver.class);
        intent.putExtra("title", reminder.getTitle());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                AppConstants.ALARM_REQUEST_CODE_MAINTENANCE_BASE + reminder.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        long triggerAtMillis = reminder.getDueDateMillis();

        boolean canExact = canScheduleExact(context);

        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
                return true;
            }
            alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            return false;
        } catch (SecurityException e) {
            alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
            return false;
        }
    }

    public static boolean canScheduleExact(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            return am != null && am.canScheduleExactAlarms();
        }
        return true;
    }

    public static void requestExactAlarmPermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                intent.setData(Uri.parse("package:" + context.getPackageName()));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            } catch (Exception ignored) {
            }
        }
    }
}
