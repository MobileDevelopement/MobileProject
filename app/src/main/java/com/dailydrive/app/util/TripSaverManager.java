package com.dailydrive.app.util;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.BatteryManager;

import androidx.work.WorkManager;

public class TripSaverManager {

    private static final String PREFS_NAME = "trip_saver_prefs";
    private static final String KEY_TRIP_SAVER_ACTIVE = "key_trip_saver_active";
    private static final String KEY_LAST_BATTERY_PERCENT = "key_last_battery_percent";
    private static final String KEY_LAST_CHARGING_STATE = "key_last_charging_state";

    public static final String ACTION_TRIP_SAVER_CHANGED =
            "com.dailydrive.app.ACTION_TRIP_SAVER_CHANGED";

    public static final String EXTRA_TRIP_SAVER_ACTIVE = "extra_trip_saver_active";
    public static final String EXTRA_BATTERY_PERCENT = "extra_battery_percent";
    public static final String EXTRA_IS_CHARGING = "extra_is_charging";

    private TripSaverManager() {
    }

    public static void evaluateAndApply(Context context) {
        Context appContext = context.getApplicationContext();

        BatterySnapshot snapshot = readBatterySnapshot(appContext);

        boolean shouldActivate = shouldActivateTripSaver(
                snapshot.batteryPercent,
                snapshot.isCharging
        );

        setTripSaverActive(
                appContext,
                shouldActivate,
                snapshot.batteryPercent,
                snapshot.isCharging
        );
    }

    public static boolean shouldActivateTripSaver(int batteryPercent, boolean isCharging) {
        return batteryPercent <= AppConstants.TRIP_SAVER_BATTERY_THRESHOLD && !isCharging;    }

    public static BatterySnapshot readBatterySnapshot(Context context) {
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        Intent batteryStatus = context.getApplicationContext().registerReceiver(null, filter);

        if (batteryStatus == null) {
            return new BatterySnapshot(-1, false);
        }

        int level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);

        int status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean isCharging =
                status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL;

        int percent = -1;
        if (level >= 0 && scale > 0) {
            percent = Math.round((level * 100f) / scale);
        }

        return new BatterySnapshot(percent, isCharging);
    }

    public static void setTripSaverActive(
            Context context,
            boolean active,
            int batteryPercent,
            boolean isCharging
    ) {
        Context appContext = context.getApplicationContext();

        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean oldActive = prefs.getBoolean(KEY_TRIP_SAVER_ACTIVE, false);

        prefs.edit()
                .putBoolean(KEY_TRIP_SAVER_ACTIVE, active)
                .putInt(KEY_LAST_BATTERY_PERCENT, batteryPercent)
                .putBoolean(KEY_LAST_CHARGING_STATE, isCharging)
                .apply();

        if (active) {
            pauseNonEssentialWorkers(appContext);
        } else {
            allowNonEssentialWorkers(appContext);
        }

        if (oldActive != active) {
            broadcastTripSaverState(appContext, active, batteryPercent, isCharging);
        }
    }

    public static boolean isTripSaverActive(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_TRIP_SAVER_ACTIVE, false);
    }

    public static int getLastBatteryPercent(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_LAST_BATTERY_PERCENT, -1);
    }

    public static boolean getLastChargingState(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_LAST_CHARGING_STATE, false);
    }

    private static void pauseNonEssentialWorkers(Context context) {
        WorkManager workManager = WorkManager.getInstance(context);
        for (String tag : WorkTags.TRIP_SAVER_CANCELLABLE) {
            workManager.cancelAllWorkByTag(tag);
        }
    }

    private static void allowNonEssentialWorkers(Context context) {
        com.dailydrive.app.worker.SmartParkingWorker.schedulePeriodic(context);
        com.dailydrive.app.worker.ParkingUploadWorker.enqueue(context);
        com.dailydrive.app.util.MaintenancePeriodicScheduler.start(context);
    }

    private static void broadcastTripSaverState(
            Context context,
            boolean active,
            int batteryPercent,
            boolean isCharging
    ) {
        Intent intent = new Intent(ACTION_TRIP_SAVER_CHANGED);
        intent.setPackage(context.getPackageName());
        intent.putExtra(EXTRA_TRIP_SAVER_ACTIVE, active);
        intent.putExtra(EXTRA_BATTERY_PERCENT, batteryPercent);
        intent.putExtra(EXTRA_IS_CHARGING, isCharging);
        context.sendBroadcast(intent);
    }

    public static class BatterySnapshot {
        public final int batteryPercent;
        public final boolean isCharging;

        public BatterySnapshot(int batteryPercent, boolean isCharging) {
            this.batteryPercent = batteryPercent;
            this.isCharging = isCharging;
        }
    }
}