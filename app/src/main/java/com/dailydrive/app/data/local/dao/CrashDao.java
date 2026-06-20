package com.dailydrive.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.dailydrive.app.data.local.entity.CrashEvent;

import java.util.List;

@Dao
public interface CrashDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(CrashEvent event);

    /** All events newest-first — observed by CrashFragment RecyclerView */
    @Query("SELECT * FROM crash_event ORDER BY detected_at_millis DESC")
    LiveData<List<CrashEvent>> getAllEvents();

    /** Last 5 events for the dashboard badge */
    @Query("SELECT * FROM crash_event ORDER BY detected_at_millis DESC LIMIT 5")
    LiveData<List<CrashEvent>> getRecentEvents();

    /** Pending uploads — queried on background thread by CrashUploadWorker */
    @Query("SELECT * FROM crash_event WHERE uploaded_to_server = 0 ORDER BY detected_at_millis ASC")
    List<CrashEvent> getPendingUploads();

    @Query("UPDATE crash_event SET uploaded_to_server = 1 WHERE id = :id")
    void markUploaded(long id);

    @Query("DELETE FROM crash_event WHERE id = :id")
    void deleteById(long id);
}
