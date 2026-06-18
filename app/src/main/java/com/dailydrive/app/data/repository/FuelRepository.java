package com.dailydrive.app.data.repository;


import androidx.lifecycle.LiveData;

import com.dailydrive.app.data.local.dao.FuelDao;
import com.dailydrive.app.data.local.entity.FuelEntry;
import com.dailydrive.app.data.remote.api.ApiService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FuelRepository {

    private FuelDao fuelDao;
    private ApiService apiService;
    private ExecutorService executorService;

    public FuelRepository(FuelDao fuelDao, ApiService apiService) {
        this.fuelDao = fuelDao;
        this.apiService = apiService;
        this.executorService = Executors.newSingleThreadExecutor();
    }

    public void saveEntry(FuelEntry entry) {
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                fuelDao.insert(entry);
            }
        });
    }

    public LiveData<List<FuelEntry>> getAllEntries() {
        return fuelDao.getAllEntries();
    }

    public List<FuelEntry> getUnsyncedEntries() throws ExecutionException, InterruptedException{
        List<FuelEntry> unsyncedList = new ArrayList<>();
        unsyncedList = executorService.submit(()->fuelDao.getUnsynced()).get();
        return unsyncedList;
    }

    public void markEntriesSynced(List<Long> ids) {
           executorService.execute(new Runnable() {
               @Override
               public void run() {
                   fuelDao.markSynced(ids);
               }
           });
    }

    public Float getAverageConsumption() {
        Float avgConsumption = 0f;
        try {
            avgConsumption = executorService.submit(() -> fuelDao.getAverageConsumptionPer100Km()).get();
        } catch (ExecutionException ee) {
            ee.fillInStackTrace();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return avgConsumption == null? 0f : avgConsumption;
    }


}
