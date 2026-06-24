package com.dailydrive.app.data.local.dao;

import androidx.annotation.WorkerThread;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.dailydrive.app.data.local.entity.FuelEntry;

import java.util.List;


@Dao
public interface FuelDao {

    @Insert
    long insert(FuelEntry entry);

    @Query("Select * from fuel_entry order by logged_at_millis desc")
    LiveData<List<FuelEntry>> getAllEntries();

    @WorkerThread
    @Query("Select * from fuel_entry where synced_to_server = 0")
    List<FuelEntry> getUnsynced();

    @WorkerThread
    @Query("select avg((amount_liters*100.0)/odometer_km) from fuel_entry where odometer_km > 0")
    Float getAverageConsumptionPer100Km();

    @WorkerThread
    @Query("UPDATE fuel_entry SET synced_to_server = 1 WHERE id IN (:ids)")
    void markSynced(List<Long> ids);

    @WorkerThread
    @Query("SELECT odometer_km FROM fuel_entry ORDER BY logged_at_millis DESC LIMIT 1")
    Float getLatestOdometerKm();

}
