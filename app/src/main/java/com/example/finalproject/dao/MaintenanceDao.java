package com.example.finalproject.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.finalproject.entity.MaintenanceReminder;

import java.util.List;

/**
 * DAO for maintenance_reminder table.
 * Method signatures follow Section 3.6 of the Project Standards:
 *  insert(reminder)          -> long
 *  update(reminder)          -> void
 *  getActiveReminders()      -> LiveData<List<MaintenanceReminder>>  (Flow<List<...>> equivalent in Java)
 *  updateCurrentOdometer(km) -> void
 */

@Dao
public interface MaintenanceDao {

    @Insert
    long insert(MaintenanceReminder reminder);

    @Update
    void update(MaintenanceReminder reminder);

    @Query("SELECT * FROM maintenance_reminder")
    List<MaintenanceReminder> getAllReminders();

    @Query("SELECT * FROM maintenance_reminder WHERE completed = 0")
    List<MaintenanceReminder> getActiveReminders();

    @Query(
            "UPDATE maintenance_reminder " +
                    "SET currentKm = :km"
    )
    void updateCurrentOdometer(float km);
}
