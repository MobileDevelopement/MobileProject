package com.dailydrive.app.receiver;

import android.content.Context;

import com.dailydrive.app.util.TripSaverManager;

public class WorkManagerScheduler {

    public static void scheduleAllNonEssentialWorkers(Context context) {
        TripSaverManager.setTripSaverActive(
                context,
                false,
                TripSaverManager.getLastBatteryPercent(context),
                TripSaverManager.getLastChargingState(context)
        );
    }

    public static void cancelAllNonEssentialWorkers(Context context) {
        TripSaverManager.setTripSaverActive(
                context,
                true,
                TripSaverManager.getLastBatteryPercent(context),
                TripSaverManager.getLastChargingState(context)
        );
    }

    public static void scheduleChargingDependentWork(Context context) {
        scheduleAllNonEssentialWorkers(context);
    }

    public static void cancelChargingDependentWork(Context context) {
        cancelAllNonEssentialWorkers(context);
    }

    public static void restoreWorkersAfterBoot(Context context) {
        TripSaverManager.evaluateAndApply(context);
    }
}