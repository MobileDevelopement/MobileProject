package com.dailydrive.ruba.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.dailydrive.ruba.model.ParkingLocation;

import java.util.List;

@Dao
public interface ParkingLocationDao {

    @Insert
    void insert(ParkingLocation parkingLocation);

    @Update
    void update(ParkingLocation parkingLocation);

    @Delete
    void delete(ParkingLocation parkingLocation);

    @Query("SELECT * FROM parking_locations")
    List<ParkingLocation> getAllLocations();
}