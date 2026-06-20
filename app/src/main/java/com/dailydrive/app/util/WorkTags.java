package com.dailydrive.app.util;

public final class WorkTags {

    private WorkTags() {}

    public static final String WORK_TAG_PARKING_LOG   = "work_tag_parking_log";
    public static final String WORK_TAG_SMART_PARKING = "work_tag_smart_parking";
    public static final String WORK_TAG_FUEL_SYNC     = "work_tag_fuel_sync";
    public static final String WORK_TAG_MAINTENANCE   = "work_tag_maintenance_check";
    public static final String WORK_TAG_CRASH_UPLOAD  = "work_tag_crash_upload";
    public static final String WORK_TAG_TRIP_COLLECT  = "work_tag_trip_collect";
    public static final String WORK_TAG_TRIP_COMPRESS = "work_tag_trip_compress";
    public static final String WORK_TAG_TRIP_UPLOAD   = "work_tag_trip_upload";

    /** All tags cancelled by TripSaver mode — CrashUpload and ParkingLog are NOT here */
    public static final String[] TRIP_SAVER_CANCELLABLE = {
        WORK_TAG_SMART_PARKING,
        WORK_TAG_FUEL_SYNC,
        WORK_TAG_MAINTENANCE,
        WORK_TAG_TRIP_COLLECT,
        WORK_TAG_TRIP_COMPRESS,
        WORK_TAG_TRIP_UPLOAD
    };
}
