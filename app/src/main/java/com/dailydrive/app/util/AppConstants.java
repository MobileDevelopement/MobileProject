package com.dailydrive.app.util;

public final class AppConstants {

    private AppConstants() { }


    public static final int MAX_RETRY_COUNT = 3;
    public static final long CRASH_RETRY_INTERVAL_SECONDS = 30L;

    public static final int TRIP_SAVER_BATTERY_THRESHOLD = 30;

    public static final float CRASH_THRESHOLD_G = 1.50f;
    public static final int ACCELEROMETER_SAMPLE_RATE_HZ = 50;
    public static final int CRASH_CONFIRMATION_SAMPLES = 3;

    public static final float GEOFENCE_RADIUS_METERS = 200f;
    public static final int GEOFENCE_LOITERING_DELAY_MS = 10000;

    public static final long SMART_PARKING_REPEAT_DAYS = 7L;
    public static final float SMART_PARKING_CLUSTER_RADIUS_M = 100f;
    public static final int SMART_PARKING_MIN_VISITS = 3;

    public static final long MAINTENANCE_CHECK_REPEAT_DAYS = 7L;
    public static final int ALARM_REQUEST_CODE_MAINTENANCE_BASE = 3000;

    public static final float GPS_WEAK_ACCURACY_THRESHOLD_M = 50f;

    public static final String CHANNEL_CRASH_DETECTOR = "channel_crash_detector";
    public static final String CHANNEL_MAINTENANCE = "channel_maintenance";
    public static final String CHANNEL_GEOFENCE = "channel_geofence";
    public static final String CHANNEL_SYNC = "channel_sync";

    public static final int NOTIF_ID_CRASH_SERVICE = 1001;
    public static final int NOTIF_ID_CRASH_DETECTED = 1003;
    public static final int NOTIF_ID_GEOFENCE_SERVICE = 1002;
    public static final int NOTIF_ID_MAINTENANCE_BASE = 2000;
    public static final int NOTIF_ID_PARKING_SAVED = 2100;
    public static final int NOTIF_ID_PARKING_APPROXIMATE = 2101;

    public static final String PREF_CAR_BLUETOOTH_ADDRESS = "pref_car_bluetooth_address";
    public static final String PREF_CURRENT_ODOMETER_KM = "pref_current_odometer_km";
    public static final String PREF_TRIP_SAVER_ENABLED = "pref_trip_saver_enabled";
    public static final String PREF_LAST_SYNC_MILLIS = "pref_last_sync_millis";
    public static final String PREF_TRIP_SAVER_ACTIVE = "trip_saver_active";
    public static final String PREF_CRASH_SERVICE_ACTIVE = "pref_crash_service_active";
}
