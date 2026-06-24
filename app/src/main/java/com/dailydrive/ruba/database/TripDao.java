package com.dailydrive.ruba.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.dailydrive.ruba.model.TripEntity;

import java.util.List;

@Dao
public interface TripDao {

    @Insert
    void insertTrip(TripEntity trip);

    @Delete
    void deleteTrip(TripEntity trip);

    @Query("SELECT * FROM trips")
    List<TripEntity> getAllTrips();

    @Query("SELECT * FROM trips WHERE tripDate >= :startDate")
    List<TripEntity> getTripsForLastWeek(long startDate);
}