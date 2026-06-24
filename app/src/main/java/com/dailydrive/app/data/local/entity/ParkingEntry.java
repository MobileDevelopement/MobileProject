package com.dailydrive.app.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity(tableName = "parking_entry")
public class ParkingEntry {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private long id;

    @ColumnInfo(name = "latitude")
    private double latitude;

    @ColumnInfo(name = "longitude")
    private double longitude;

    @ColumnInfo(name = "accuracy_meters")
    private float accuracyMeters;

    @ColumnInfo(name = "is_approximate")
    private boolean approximate;

    @ColumnInfo(name = "captured_at_millis")
    private long capturedAtMillis;

    @ColumnInfo(name = "synced_to_server")
    private boolean syncedToServer;

    @ColumnInfo(name = "label")
    private String label;

    public ParkingEntry() { }

    @Ignore
    public ParkingEntry(double latitude, double longitude, float accuracyMeters, boolean approximate,
                        long capturedAtMillis, boolean syncedToServer, String label) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.accuracyMeters = accuracyMeters;
        this.approximate = approximate;
        this.capturedAtMillis = capturedAtMillis;
        this.syncedToServer = syncedToServer;
        this.label = label;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public float getAccuracyMeters() { return accuracyMeters; }
    public void setAccuracyMeters(float accuracyMeters) { this.accuracyMeters = accuracyMeters; }
    public boolean isApproximate() { return approximate; }
    public void setApproximate(boolean approximate) { this.approximate = approximate; }
    public long getCapturedAtMillis() { return capturedAtMillis; }
    public void setCapturedAtMillis(long capturedAtMillis) { this.capturedAtMillis = capturedAtMillis; }
    public boolean isSyncedToServer() { return syncedToServer; }
    public void setSyncedToServer(boolean syncedToServer) { this.syncedToServer = syncedToServer; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
}
