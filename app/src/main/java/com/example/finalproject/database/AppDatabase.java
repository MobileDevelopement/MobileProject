package com.example.finalproject.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.finalproject.dao.MaintenanceDao;
import com.example.finalproject.entity.MaintenanceReminder;

@Database(
        entities = {MaintenanceReminder.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase INSTANCE;

    public abstract MaintenanceDao maintenanceDao();

    public static synchronized AppDatabase getInstance(
            Context context
    ) {

        if (INSTANCE == null) {

            INSTANCE =
                    Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "daily_drive_db"
                            )
                            .allowMainThreadQueries()
                            .fallbackToDestructiveMigration()
                            .build();
        }

        return INSTANCE;
    }
}