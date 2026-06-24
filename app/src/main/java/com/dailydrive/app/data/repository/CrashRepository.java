package com.dailydrive.app.data.repository;

import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import com.dailydrive.app.data.local.dao.CrashDao;
import com.dailydrive.app.data.local.entity.CrashEvent;
import com.dailydrive.app.data.remote.api.ApiService;

import java.io.IOException;
import java.util.List;

import retrofit2.Response;


public class CrashRepository {

    private final CrashDao dao;
    private final ApiService api;

    public CrashRepository(CrashDao dao, ApiService api) {
        this.dao = dao;
        this.api = api;
    }


    public interface InsertCallback {
        void onInserted(long id);
    }

    public void saveEvent(final CrashEvent event, final InsertCallback callback) {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                final long id = dao.insert(event);
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onInserted(id);
                    }
                });
            }
        };
        Thread thread = new Thread(task);
        thread.start();
    }


    public LiveData<List<CrashEvent>> getAllEvents() {
        return dao.getAllEvents();
    }

    public LiveData<List<CrashEvent>> getRecentEvents() {
        return dao.getRecentEvents();
    }


    public List<CrashEvent> getPendingUploads() {
        return dao.getPendingUploads();
    }

    public void markUploaded(long id) {
        dao.markUploaded(id);
    }


    public boolean uploadEvent(CrashEvent event) {
        try {
            Response<Void> response = api.uploadCrashEvent(
                    event.id,
                    event.detectedAtMillis,
                    event.peakAccelerationG,
                    event.latitude,
                    event.longitude
            ).execute();
            return response.isSuccessful();
        } catch (IOException e) {
            return false;
        }
    }
}
