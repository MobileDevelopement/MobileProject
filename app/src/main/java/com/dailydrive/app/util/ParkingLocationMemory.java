package com.dailydrive.app.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;

public final class ParkingLocationMemory {

    private static final String PREFS = "parking_location_memory";
    private static final String KEY_LATITUDE = "latitude";
    private static final String KEY_LONGITUDE = "longitude";
    private static final String KEY_ACCURACY = "accuracy";
    private static final String KEY_TIME = "time";
    private static final String KEY_HAS_STRONG = "has_strong";

    private ParkingLocationMemory() { }

    public static void rememberIfStrong(Context context, Location location) {
        if (context == null || location == null) return;
        if (!location.hasAccuracy() || location.getAccuracy() <= AppConstants.GPS_WEAK_ACCURACY_THRESHOLD_M) {
            SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            prefs.edit()
                    .putBoolean(KEY_HAS_STRONG, true)
                    .putString(KEY_LATITUDE, Double.toString(location.getLatitude()))
                    .putString(KEY_LONGITUDE, Double.toString(location.getLongitude()))
                    .putFloat(KEY_ACCURACY, location.hasAccuracy() ? location.getAccuracy() : 0f)
                    .putLong(KEY_TIME, System.currentTimeMillis())
                    .apply();
        }
    }

    public static Snapshot getLastStrongLocation(Context context) {
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (!prefs.getBoolean(KEY_HAS_STRONG, false)) return null;
        try {
            return new Snapshot(
                    Double.parseDouble(prefs.getString(KEY_LATITUDE, "0")),
                    Double.parseDouble(prefs.getString(KEY_LONGITUDE, "0")),
                    prefs.getFloat(KEY_ACCURACY, AppConstants.GPS_WEAK_ACCURACY_THRESHOLD_M),
                    prefs.getLong(KEY_TIME, 0L)
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static class Snapshot {
        public final double latitude;
        public final double longitude;
        public final float accuracyMeters;
        public final long capturedAtMillis;

        public Snapshot(double latitude, double longitude, float accuracyMeters, long capturedAtMillis) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.accuracyMeters = accuracyMeters;
            this.capturedAtMillis = capturedAtMillis;
        }
    }
}
