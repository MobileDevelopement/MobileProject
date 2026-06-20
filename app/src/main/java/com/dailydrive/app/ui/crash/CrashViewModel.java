package com.dailydrive.app.ui.crash;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.local.entity.CrashEvent;
import com.dailydrive.app.data.remote.api.ApiService;
import com.dailydrive.app.data.repository.CrashRepository;
import com.dailydrive.app.service.CrashDetectorService;
import com.dailydrive.app.util.AppConstants;
import com.dailydrive.app.util.WorkTags;

import java.util.List;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * CrashViewModel — Alaa
 *
 * Exposes LiveData to CrashFragment:
 *   • serviceRunning        — CrashDetectorService on/off
 *   • accelerometerReading  — live G-force for the gauge (only when fragment visible)
 *   • recentEvents          — last 5 crash events from Room DB
 *   • workerStatus          — CrashUploadWorker WorkInfo list
 *   • tripSaverActive       — TripSaver mode flag
 */
public class CrashViewModel extends AndroidViewModel implements SensorEventListener {

    private final CrashRepository repository;
    private final SensorManager sensorManager;
    private final WorkManager workManager;

    private final MutableLiveData<Boolean> serviceRunning    = new MutableLiveData<>(false);
    private final MutableLiveData<Float>   accelerometerReading = new MutableLiveData<>(0f);
    private final MutableLiveData<Boolean> tripSaverActive   = new MutableLiveData<>(false);

    public CrashViewModel(Application application) {
        super(application);

        AppDatabase db = AppDatabase.getInstance(application);
        ApiService api = new Retrofit.Builder()
                .baseUrl("https://api.dailydrive.app/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
        repository   = new CrashRepository(db.crashDao(), api);
        sensorManager = (SensorManager) application.getSystemService(Context.SENSOR_SERVICE);
        workManager  = WorkManager.getInstance(application);

        refreshTripSaverState();
    }

    // ── Exposed LiveData ───────────────────────────────────────────────────

    public LiveData<Boolean> getServiceRunning()         { return serviceRunning; }
    public LiveData<Float>   getAccelerometerReading()   { return accelerometerReading; }
    public LiveData<Boolean> getTripSaverActive()        { return tripSaverActive; }

    public LiveData<List<CrashEvent>> getRecentEvents() {
        return repository.getRecentEvents();
    }

    public LiveData<List<WorkInfo>> getWorkerStatus() {
        return workManager.getWorkInfosByTagLiveData(WorkTags.WORK_TAG_CRASH_UPLOAD);
    }

    // ── Service control ────────────────────────────────────────────────────

    public void startService() {
        CrashDetectorService.start(getApplication());
        serviceRunning.setValue(true);
        registerLiveSensor();
    }

    public void stopService() {
        CrashDetectorService.stop(getApplication());
        serviceRunning.setValue(false);
        unregisterLiveSensor();
    }

    // ── Live sensor (only when fragment is visible) ────────────────────────

    public void registerLiveSensor() {
        Sensor accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (accel != null) {
            sensorManager.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI);
        }
    }

    public void unregisterLiveSensor() {
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) return;
        float x = event.values[0], y = event.values[1], z = event.values[2];
        float magnitude = (float) Math.sqrt(x * x + y * y + z * z);
        accelerometerReading.postValue(magnitude / SensorManager.GRAVITY_EARTH);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    // ── TripSaver ──────────────────────────────────────────────────────────

    private void refreshTripSaverState() {
        SharedPreferences prefs = getApplication()
                .getSharedPreferences("dailydrive_prefs", Context.MODE_PRIVATE);
        tripSaverActive.setValue(prefs.getBoolean(AppConstants.PREF_TRIP_SAVER_ACTIVE, false));
    }

    @Override
    protected void onCleared() {
        unregisterLiveSensor();
        super.onCleared();
    }
}
