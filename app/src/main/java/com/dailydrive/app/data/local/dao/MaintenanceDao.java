package com.dailydrive.app.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.dailydrive.app.data.local.entity.MaintenanceReminder;

import java.util.List;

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

    @Query("UPDATE maintenance_reminder SET currentKm = :km")
    void updateCurrentOdometer(float km);
}
