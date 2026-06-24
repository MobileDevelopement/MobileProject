package com.dailydrive.ruba.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.dailydrive.ruba.model.ParkingLocation;
import com.dailydrive.ruba.model.TripEntity;

@Database(
        entities = {
                ParkingLocation.class,
                TripEntity.class
        },
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ParkingLocationDao parkingLocationDao();

    public abstract TripDao tripDao();
}