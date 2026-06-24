package com.dailydrive.app.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.dailydrive.app.R;
import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.local.entity.CrashEvent;
import com.dailydrive.app.data.remote.api.ApiService;
import com.dailydrive.app.data.repository.CrashRepository;
import com.dailydrive.app.ui.crash.CrashConfirmationActivity;
import com.dailydrive.app.util.AppConstants;
import com.dailydrive.app.worker.CrashUploadWorker;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CrashDetectorService extends Service implements SensorEventListener {

    public static final String ACTION_CANCEL_PENDING_CRASH =
            "com.dailydrive.app.ACTION_CANCEL_PENDING_CRASH";

    public static final String ACTION_CONFIRM_PENDING_CRASH =
            "com.dailydrive.app.ACTION_CONFIRM_PENDING_CRASH";

    public static final String EXTRA_PEAK_G = "extra_peak_g";
    public static final String EXTRA_LATITUDE = "extra_latitude";
    public static final String EXTRA_LONGITUDE = "extra_longitude";
    public static final String EXTRA_HAS_LATITUDE = "extra_has_latitude";
    public static final String EXTRA_HAS_LONGITUDE = "extra_has_longitude";
    public static final String EXTRA_DETECTED_AT = "extra_detected_at";

    private static final String CHANNEL_CRASH_ALERT = "channel_crash_alert";
    private static final int NOTIF_ID_CRASH_CONFIRMATION = 3001;

    private static final long CRASH_CONFIRMATION_WINDOW_MS = 20_000L;
    private static final long CRASH_COOLDOWN_MS = 5_000L;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private FusedLocationProviderClient fusedLocationClient;
    private CrashRepository repository;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private Location lastLocation = null;

    private int aboveThresholdCount = 0;
    private boolean crashCooldownActive = false;
    private boolean pendingCrashActive = false;

    private float pendingPeakG;
    private Double pendingLatitude;
    private Double pendingLongitude;
    private long pendingDetectedAtMillis;

    private final Runnable pendingCrashTimeoutRunnable = this::finalizePendingCrash;

    @Override
    public void onCreate() {
        super.onCreate();

        AppDatabase db = AppDatabase.getInstance(this);

        ApiService api = new Retrofit.Builder()
                .baseUrl("https://api.dailydrive.app/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);

        repository = new CrashRepository(db.crashDao(), api);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        createNotificationChannels();
        startForegroundWithNotification();
        registerAccelerometer();
        fetchLastLocation();

        setServiceActive(this, true);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();

            if (ACTION_CANCEL_PENDING_CRASH.equals(action)) {
                cancelPendingCrash();
                return START_STICKY;
            }

            if (ACTION_CONFIRM_PENDING_CRASH.equals(action)) {
                readPendingCrashFromIntentIfNeeded(intent);
                finalizePendingCrash();
                return START_STICKY;
            }
        }

        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        setServiceActive(this, false);

        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }

        mainHandler.removeCallbacks(pendingCrashTimeoutRunnable);

        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) {
            return;
        }

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        float magnitude = (float) Math.sqrt(x * x + y * y + z * z);
        float magnitudeG = magnitude / SensorManager.GRAVITY_EARTH;

        if (magnitudeG >= AppConstants.CRASH_THRESHOLD_G) {
            aboveThresholdCount++;

            if (aboveThresholdCount >= AppConstants.CRASH_CONFIRMATION_SAMPLES
                    && !crashCooldownActive
                    && !pendingCrashActive) {
                onCrashDetected(magnitudeG);
            }

        } else {
            aboveThresholdCount = 0;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private void registerAccelerometer() {
        if (accelerometer != null) {
            sensorManager.registerListener(
                    this,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_GAME
            );
        }
    }

    private void fetchLastLocation() {
        try {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(location -> lastLocation = location);
        } catch (SecurityException ignored) {
        }
    }

    private void onCrashDetected(float peakG) {
        crashCooldownActive = true;
        pendingCrashActive = true;
        aboveThresholdCount = 0;

        fetchLastLocation();

        pendingPeakG = peakG;
        pendingDetectedAtMillis = System.currentTimeMillis();

        pendingLatitude = lastLocation != null ? lastLocation.getLatitude() : null;
        pendingLongitude = lastLocation != null ? lastLocation.getLongitude() : null;

        launchCrashConfirmationActivity();
        postCrashConfirmationNotification();

        mainHandler.removeCallbacks(pendingCrashTimeoutRunnable);
        mainHandler.postDelayed(pendingCrashTimeoutRunnable, CRASH_CONFIRMATION_WINDOW_MS);
    }

    private void launchCrashConfirmationActivity() {
        Intent intent = new Intent(this, CrashConfirmationActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra(EXTRA_PEAK_G, pendingPeakG);
        intent.putExtra(EXTRA_LATITUDE, pendingLatitude != null ? pendingLatitude : 0);
        intent.putExtra(EXTRA_LONGITUDE, pendingLongitude != null ? pendingLongitude : 0);
        intent.putExtra(EXTRA_HAS_LATITUDE, pendingLatitude != null);
        intent.putExtra(EXTRA_HAS_LONGITUDE, pendingLongitude != null);
        intent.putExtra(EXTRA_DETECTED_AT, pendingDetectedAtMillis);

        startActivity(intent);
    }

    private void cancelPendingCrash() {
        pendingCrashActive = false;
        aboveThresholdCount = 0;

        mainHandler.removeCallbacks(pendingCrashTimeoutRunnable);

        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.cancel(NOTIF_ID_CRASH_CONFIRMATION);
        }

        mainHandler.postDelayed(() -> crashCooldownActive = false, CRASH_COOLDOWN_MS);
    }

    private void finalizePendingCrash() {
        if (!pendingCrashActive) {
            return;
        }

        pendingCrashActive = false;

        mainHandler.removeCallbacks(pendingCrashTimeoutRunnable);

        final long detectedAt = pendingDetectedAtMillis;
        final float peak = pendingPeakG;
        final Double lat = pendingLatitude;
        final Double lon = pendingLongitude;

        Runnable task = new Runnable() {
            @Override
            public void run() {
                CrashEvent event = new CrashEvent(
                        detectedAt,
                        peak,
                        lat,
                        lon
                );

                repository.saveEvent(event, new CrashRepository.InsertCallback() {
                    @Override
                    public void onInserted(long savedId) {
                        CrashUploadWorker.enqueue(getApplicationContext(), savedId);
                        postCrashFinalNotification(peak);
                    }
                });

                mainHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        crashCooldownActive = false;
                    }
                }, CRASH_COOLDOWN_MS);
            }
        };
        Thread thread = new Thread(task);
        thread.start();
    }

    private void readPendingCrashFromIntentIfNeeded(Intent intent) {
        if (pendingCrashActive) {
            return;
        }

        pendingCrashActive = true;

        pendingPeakG = intent.getFloatExtra(EXTRA_PEAK_G, 0f);

        boolean hasLat = intent.getBooleanExtra(EXTRA_HAS_LATITUDE, false);
        boolean hasLon = intent.getBooleanExtra(EXTRA_HAS_LONGITUDE, false);

        pendingLatitude = hasLat ? intent.getDoubleExtra(EXTRA_LATITUDE, 0) : null;
        pendingLongitude = hasLon ? intent.getDoubleExtra(EXTRA_LONGITUDE, 0) : null;

        pendingDetectedAtMillis = intent.getLongExtra(
                EXTRA_DETECTED_AT,
                System.currentTimeMillis()
        );
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    AppConstants.CHANNEL_CRASH_DETECTOR,
                    "Crash Detector",
                    NotificationManager.IMPORTANCE_LOW
            );
            serviceChannel.setDescription("DailyDrive crash detection service");

            NotificationChannel alertChannel = new NotificationChannel(
                    CHANNEL_CRASH_ALERT,
                    "Crash Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            alertChannel.setDescription("Possible crash confirmation alerts");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
                manager.createNotificationChannel(alertChannel);
            }
        }
    }

    private void startForegroundWithNotification() {
        Notification notification = new NotificationCompat.Builder(
                this,
                AppConstants.CHANNEL_CRASH_DETECTOR
        )
                .setContentTitle("Crash Detector active")
                .setContentText("Monitoring accelerometer — keeps running if you leave the app.")
                .setSmallIcon(R.drawable.ic_shield)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();

        startForeground(AppConstants.NOTIF_ID_CRASH_SERVICE, notification);
    }

    private void postCrashConfirmationNotification() {
        Intent openIntent = new Intent(this, CrashConfirmationActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        openIntent.putExtra(EXTRA_PEAK_G, pendingPeakG);
        openIntent.putExtra(EXTRA_LATITUDE, pendingLatitude != null ? pendingLatitude : 0);
        openIntent.putExtra(EXTRA_LONGITUDE, pendingLongitude != null ? pendingLongitude : 0);
        openIntent.putExtra(EXTRA_HAS_LATITUDE, pendingLatitude != null);
        openIntent.putExtra(EXTRA_HAS_LONGITUDE, pendingLongitude != null);
        openIntent.putExtra(EXTRA_DETECTED_AT, pendingDetectedAtMillis);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                2001,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_CRASH_ALERT)
                .setContentTitle("Possible crash detected")
                .setContentText("Tap to confirm you are safe within 20 seconds.")
                .setSmallIcon(R.drawable.ic_warning)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build();

        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(NOTIF_ID_CRASH_CONFIRMATION, notification);
        }
    }

    private void postCrashFinalNotification(float peakG) {
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_CRASH_ALERT)
                .setContentTitle("Crash event saved")
                .setContentText(String.format("Peak: %.1f G — emergency data upload started.", peakG))
                .setSmallIcon(R.drawable.ic_warning)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build();

        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(AppConstants.NOTIF_ID_CRASH_DETECTED, notification);
        }
    }

    public static void start(Context context) {
        Intent intent = new Intent(context, CrashDetectorService.class);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    public static void stop(Context context) {
        context.stopService(new Intent(context, CrashDetectorService.class));
    }


    public static void setServiceActive(Context context, boolean active) {
        context.getSharedPreferences("dailydrive_prefs", Context.MODE_PRIVATE)
                .edit()
                .putBoolean(AppConstants.PREF_CRASH_SERVICE_ACTIVE, active)
                .apply();
    }

    public static boolean isServiceActive(Context context) {
        return context.getSharedPreferences("dailydrive_prefs", Context.MODE_PRIVATE)
                .getBoolean(AppConstants.PREF_CRASH_SERVICE_ACTIVE, false);
    }
}