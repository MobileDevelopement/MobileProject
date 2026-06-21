package com.example.finalproject.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room entity representing a single maintenance reminder.
 * Table: maintenance_reminder
 *
 * Two reminder types are supported (see {@link ReminderType}):
 *  - DATE_BASED -> tracked via AlarmManager (exact alarm on dueDateMillis)
 *  - KM_BASED   -> tracked via PeriodicWorkRequest (checked weekly against currentKm)
 *
 * All writes happen offline-first into Room; syncedToServer marks whether
 * the reminder has been pushed to the backend yet.
 */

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

    public MaintenanceReminder(
            String title,
            ReminderType type,
            Long dueDateMillis,
            Float dueKm,
            float currentKm
    ) {
        this.title = title;
        this.type = type;
        this.dueDateMillis = dueDateMillis;
        this.dueKm = dueKm;
        this.currentKm = currentKm;
        this.completed = false;
        this.syncedToServer = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public ReminderType getType() {
        return type;
    }

    public Long getDueDateMillis() {
        return dueDateMillis;
    }

    public Float getDueKm() {
        return dueKm;
    }

    public float getCurrentKm() {
        return currentKm;
    }

    public void setCurrentKm(float currentKm) {
        this.currentKm = currentKm;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isSyncedToServer() {
        return syncedToServer;
    }

    public void setSyncedToServer(boolean syncedToServer) {
        this.syncedToServer = syncedToServer;
    }
}