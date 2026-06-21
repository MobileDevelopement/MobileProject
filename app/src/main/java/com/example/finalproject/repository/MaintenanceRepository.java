package com.example.finalproject.repository;

import androidx.lifecycle.LiveData;

import com.example.finalproject.dao.MaintenanceDao;
import com.example.finalproject.entity.MaintenanceReminder;

import java.util.List;

/**
 * Repository for MaintenanceReminder. Offline-first: all reads/writes
 * go through Room first; server sync is handled separately by workers.
 *
 * Key methods follow Section 7 of the Project Standards:
 *  saveReminder · updateReminder · getActiveReminders · updateCurrentOdometer
 */

public class MaintenanceRepository {

    private final MaintenanceDao maintenanceDao;

    public MaintenanceRepository(
            MaintenanceDao maintenanceDao
    ) {
        this.maintenanceDao = maintenanceDao;
    }

    public long saveReminder(
            MaintenanceReminder reminder
    ) {
        return maintenanceDao.insert(reminder);
    }

    public void updateReminder(
            MaintenanceReminder reminder
    ) {
        maintenanceDao.update(reminder);
    }

    public List<MaintenanceReminder>
    getActiveReminders() {

        return maintenanceDao.getActiveReminders();
    }

    public void updateCurrentOdometer(
            float km
    ) {
        maintenanceDao.updateCurrentOdometer(km);
    }
}
