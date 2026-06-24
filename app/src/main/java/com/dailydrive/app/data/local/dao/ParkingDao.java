package com.dailydrive.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.dailydrive.app.data.local.entity.ParkingEntry;

import java.util.List;

@Dao
public interface ParkingDao {

    @Insert
    long insert(ParkingEntry entry);

    @Query("SELECT * FROM parking_entry ORDER BY captured_at_millis DESC")
    LiveData<List<ParkingEntry>> getAllEntries();

    @Query("SELECT * FROM parking_entry WHERE synced_to_server = 0 ORDER BY captured_at_millis ASC")
    List<ParkingEntry> getUnsynced();

    @Query("UPDATE parking_entry SET synced_to_server = 1 WHERE id IN (:ids)")
    void markSynced(List<Long> ids);

    @Query("SELECT * FROM parking_entry ORDER BY captured_at_millis DESC LIMIT 1")
    ParkingEntry getLatestEntry();

    @Query("SELECT * FROM parking_entry ORDER BY captured_at_millis ASC")
    List<ParkingEntry> getAllEntriesBlocking();

    @Query("UPDATE parking_entry SET label = :label WHERE id IN (:ids)")
    void updateLabel(List<Long> ids, String label);
}
