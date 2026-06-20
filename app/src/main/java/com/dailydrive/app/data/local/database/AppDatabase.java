package com.dailydrive.app.data.local.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.dailydrive.app.data.local.dao.CrashDao;
import com.dailydrive.app.data.local.entity.CrashEvent;

/**
 * AppDatabase — shared Room database.
 * Each teammate adds their @Entity to the entities array and their DAO below.
 * Bump version by 1 whenever any entity schema changes — coordinate in group chat.
 */
@Database(
    entities = {
        CrashEvent.class
        // AbdelRahman: ParkingEntry.class
        // Misk:        MaintenanceReminder.class
        // Ruba:        TripEntry.class
        // Dhoha:       FuelEntry.class
    },
    version = 1,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract CrashDao crashDao();
    // public abstract ParkingDao parkingDao();
    // public abstract MaintenanceDao maintenanceDao();
    // public abstract TripDao tripDao();
    // public abstract FuelDao fuelDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "dailydrive.db"
                    ).fallbackToDestructiveMigration().build();
                }
            }
        }
        return INSTANCE;
    }
}
