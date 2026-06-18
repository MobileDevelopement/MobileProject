package com.dailydrive.app.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "fuel_entry")
public class FuelEntry {
    @ColumnInfo(name = "id")
    @PrimaryKey(autoGenerate = true)
    private long id = 0;
    @ColumnInfo(name = "amount_liters")
    private float amountLiters;
    @ColumnInfo(name = "cost_local")
    private float costLocal;
    @ColumnInfo(name = "odometer_km")
    private float odometerKm;
    @ColumnInfo(name = "logged_at_millis")
    private long loggedAtMillis;
    @ColumnInfo(name = "synced_to_server")
    private boolean syncedToServer = false;

    public FuelEntry() {

    }
    @Ignore
    public FuelEntry(float amountLiters, float costLocal, float odometerKm,
                     long loggedAtMillis, boolean syncedToServer) {
        this.amountLiters = amountLiters;
        this.costLocal = costLocal; this.odometerKm = odometerKm;
        this.loggedAtMillis = loggedAtMillis; this.syncedToServer = syncedToServer;
    }

    //setters and getters


    public float getAmountLiters() {
        return amountLiters;
    }

    public boolean isSyncedToServer() {
        return syncedToServer;
    }

    public void setSyncedToServer(boolean syncedToServer) {
        this.syncedToServer = syncedToServer;
    }

    public long getLoggedAtMillis() {
        return loggedAtMillis;
    }

    public void setLoggedAtMillis(long loggedAtMillis) {
        this.loggedAtMillis = loggedAtMillis;
    }

    public float getOdometerKm() {
        return odometerKm;
    }

    public void setOdometerKm(float odometerKm) {
        this.odometerKm = odometerKm;
    }

    public float getCostLocal() {
        return costLocal;
    }

    public void setCostLocal(float costLocal) {
        this.costLocal = costLocal;
    }

    public void setAmountLiters(float amountLiters) {
        this.amountLiters = amountLiters;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
}

