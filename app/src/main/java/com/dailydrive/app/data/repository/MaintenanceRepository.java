package com.dailydrive.app.data.repository;

import com.dailydrive.app.data.local.dao.MaintenanceDao;
import com.dailydrive.app.data.local.entity.MaintenanceReminder;

import java.util.List;

public class MaintenanceRepository {

    private final MaintenanceDao maintenanceDao;

    public MaintenanceRepository(MaintenanceDao maintenanceDao) {
        this.maintenanceDao = maintenanceDao;
    }

    public long saveReminder(MaintenanceReminder reminder) {
        return maintenanceDao.insert(reminder);
    }

    public void updateReminder(MaintenanceReminder reminder) {
        maintenanceDao.update(reminder);
    }

    public List<MaintenanceReminder> getActiveReminders() {
        return maintenanceDao.getActiveReminders();
    }

    public void updateCurrentOdometer(float km) {
        maintenanceDao.updateCurrentOdometer(km);
    }
}
