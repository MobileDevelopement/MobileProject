package com.dailydrive.app.data.local.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.dailydrive.app.data.local.dao.CrashDao;
import com.dailydrive.app.data.local.dao.FuelDao;
import com.dailydrive.app.data.local.dao.MaintenanceDao;
import com.dailydrive.app.data.local.dao.ParkingDao;
import com.dailydrive.app.data.local.entity.CrashEvent;
import com.dailydrive.app.data.local.entity.FuelEntry;
import com.dailydrive.app.data.local.entity.MaintenanceReminder;
import com.dailydrive.app.data.local.entity.ParkingEntry;

@Database(
        entities = {
                CrashEvent.class,
                FuelEntry.class,
                MaintenanceReminder.class,
                ParkingEntry.class
        },
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract CrashDao crashDao();
    public abstract FuelDao getFuelDao();
    public abstract FuelDao fuelDao();
    public abstract MaintenanceDao maintenanceDao();
    public abstract ParkingDao parkingDao();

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
