package com.dailydrive.app.data.repository;


import androidx.lifecycle.LiveData;

import com.dailydrive.app.data.local.dao.FuelDao;
import com.dailydrive.app.data.local.entity.FuelEntry;
import com.dailydrive.app.data.remote.api.ApiService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class FuelRepository {

    private FuelDao fuelDao;
    private ApiService apiService;

    public FuelRepository(FuelDao fuelDao, ApiService apiService) {
        this.fuelDao = fuelDao;
        this.apiService = apiService;
    }

    public void saveEntry(final FuelEntry entry) {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                fuelDao.insert(entry);
            }
        };
        Thread thread = new Thread(task);
        thread.start();
    }

    public LiveData<List<FuelEntry>> getAllEntries() {
        return fuelDao.getAllEntries();
    }

    public List<FuelEntry> getUnsyncedEntries() throws ExecutionException, InterruptedException {
        final List<List<FuelEntry>> holder = new ArrayList<>();
        Runnable task = new Runnable() {
            @Override
            public void run() {
                holder.add(fuelDao.getUnsynced());
            }
        };
        Thread thread = new Thread(task);
        thread.start();
        thread.join();
        return holder.isEmpty() ? new ArrayList<>() : holder.get(0);
    }

    public void markEntriesSynced(final List<Long> ids) {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                fuelDao.markSynced(ids);
            }
        };
        Thread thread = new Thread(task);
        thread.start();
    }

    public Float getAverageConsumption() {
        final Float[] holder = new Float[1];
        Runnable task = new Runnable() {
            @Override
            public void run() {
                holder[0] = fuelDao.getAverageConsumptionPer100Km();
            }
        };
        Thread thread = new Thread(task);
        thread.start();
        try {
            thread.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return holder[0] == null ? 0f : holder[0];
    }


}
