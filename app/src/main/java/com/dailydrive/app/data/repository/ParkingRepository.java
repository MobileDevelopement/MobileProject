package com.dailydrive.app.data.repository;

import androidx.lifecycle.LiveData;

import com.dailydrive.app.data.local.dao.ParkingDao;
import com.dailydrive.app.data.local.entity.ParkingEntry;
import com.dailydrive.app.data.remote.api.ApiService;

import java.io.IOException;
import java.util.List;

import retrofit2.Response;

public class ParkingRepository {

    private final ParkingDao dao;
    private final ApiService api;

    public ParkingRepository(ParkingDao dao, ApiService api) {
        this.dao = dao;
        this.api = api;
    }

    public long saveEntryBlocking(ParkingEntry entry) {
        return dao.insert(entry);
    }

    public void saveEntry(final ParkingEntry entry) {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                dao.insert(entry);
            }
        };
        Thread thread = new Thread(task);
        thread.start();
    }

    public LiveData<List<ParkingEntry>> getAllEntries() {
        return dao.getAllEntries();
    }

    public List<ParkingEntry> getUnsyncedEntries() {
        return dao.getUnsynced();
    }

    public void markEntriesSynced(List<Long> ids) {
        dao.markSynced(ids);
    }

    public ParkingEntry getLatestEntryBlocking() {
        return dao.getLatestEntry();
    }

    public List<ParkingEntry> getAllEntriesBlocking() {
        return dao.getAllEntriesBlocking();
    }

    public void updateLabel(List<Long> ids, String label) {
        dao.updateLabel(ids, label);
    }

    public boolean uploadEntry(ParkingEntry entry) {
        if (api == null) {
            return true;
        }
        try {
            Response<Void> response = api.uploadParkingEntry(
                    entry.getId(),
                    entry.getLatitude(),
                    entry.getLongitude(),
                    entry.getAccuracyMeters(),
                    entry.isApproximate(),
                    entry.getCapturedAtMillis(),
                    entry.getLabel()
            ).execute();
            return response.isSuccessful();
        } catch (IOException e) {
            return false;
        }
    }
}
