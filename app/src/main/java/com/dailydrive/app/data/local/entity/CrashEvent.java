package com.dailydrive.app.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "crash_event")
public class CrashEvent {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "detected_at_millis")
    public long detectedAtMillis;

    @ColumnInfo(name = "peak_acceleration_g")
    public float peakAccelerationG;

    @ColumnInfo(name = "latitude")
    public Double latitude;   // nullable — null when underground / no GPS

    @ColumnInfo(name = "longitude")
    public Double longitude;

    @ColumnInfo(name = "uploaded_to_server")
    public boolean uploadedToServer = false;

    public CrashEvent(long detectedAtMillis, float peakAccelerationG,
                      Double latitude, Double longitude) {
        this.detectedAtMillis  = detectedAtMillis;
        this.peakAccelerationG = peakAccelerationG;
        this.latitude          = latitude;
        this.longitude         = longitude;
    }
}
