package com.dailydrive.app.data.repository;

import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import com.dailydrive.app.data.local.dao.CrashDao;
import com.dailydrive.app.data.local.entity.CrashEvent;
import com.dailydrive.app.data.remote.api.ApiService;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Response;

/**
 * CrashRepository — Alaa
 *
 * All DB operations run on a background ExecutorService.
 * Network calls are synchronous (called from WorkManager's background thread).
 */
public class CrashRepository {

    private final CrashDao dao;
    private final ApiService api;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public CrashRepository(CrashDao dao, ApiService api) {
        this.dao = dao;
        this.api = api;
    }

    // ── Insert ─────────────────────────────────────────────────────────────

    public interface InsertCallback {
        void onInserted(long id);
    }

    public void saveEvent(CrashEvent event, InsertCallback callback) {
        executor.execute(() -> {
            long id = dao.insert(event);
            new Handler(Looper.getMainLooper()).post(() -> callback.onInserted(id));
        });
    }

    // ── Observe ────────────────────────────────────────────────────────────

    public LiveData<List<CrashEvent>> getAllEvents() {
        return dao.getAllEvents();
    }

    public LiveData<List<CrashEvent>> getRecentEvents() {
        return dao.getRecentEvents();
    }

    // ── Called from WorkManager background thread — synchronous ───────────

    public List<CrashEvent> getPendingUploads() {
        return dao.getPendingUploads();
    }

    public void markUploaded(long id) {
        dao.markUploaded(id);
    }

    /**
     * Synchronous network call — only call from a background thread.
     * Returns true on HTTP 2xx, false on any error.
     */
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
