package com.dailydrive.app.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity(tableName = "maintenance_reminder")
public class MaintenanceReminder {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private ReminderType type;
    private Long dueDateMillis;
    private Float dueKm;
    private float currentKm;
    private boolean completed;
    private boolean syncedToServer;

    public MaintenanceReminder() { }

    @Ignore
    public MaintenanceReminder(String title, ReminderType type, Long dueDateMillis, Float dueKm, float currentKm) {
        this.title = title;
        this.type = type;
        this.dueDateMillis = dueDateMillis;
        this.dueKm = dueKm;
        this.currentKm = currentKm;
        this.completed = false;
        this.syncedToServer = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public ReminderType getType() { return type; }
    public Long getDueDateMillis() { return dueDateMillis; }
    public Float getDueKm() { return dueKm; }
    public float getCurrentKm() { return currentKm; }
    public void setCurrentKm(float currentKm) { this.currentKm = currentKm; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public boolean isSyncedToServer() { return syncedToServer; }
    public void setSyncedToServer(boolean syncedToServer) { this.syncedToServer = syncedToServer; }
}
