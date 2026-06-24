package com.dailydrive.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.dailydrive.app.ui.crash.CrashTestActivity;
import com.dailydrive.app.ui.maintenance.MaintenanceActivity;
import com.dailydrive.app.util.InsetsUtil;
import com.dailydrive.app.util.NotificationHelper;
import com.dailydrive.app.worker.SmartParkingWorker;


public class MainActivity extends AppCompatActivity {

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        InsetsUtil.applyTopAndBottomInset(findViewById(R.id.homeContent));

        NotificationHelper.createChannels(this);
        SmartParkingWorker.schedulePeriodic(this);
        requestRuntimePermissions();

        findViewById(R.id.cardParking).setOnClickListener(v ->
                startActivity(FeatureHostActivity.intentFor(this, FeatureHostActivity.FEATURE_PARKING)));

        findViewById(R.id.cardFuel).setOnClickListener(v ->
                startActivity(FeatureHostActivity.intentFor(this, FeatureHostActivity.FEATURE_FUEL)));

        findViewById(R.id.cardMaintenance).setOnClickListener(v ->
                startActivity(new Intent(this, MaintenanceActivity.class)));

        findViewById(R.id.cardCrash).setOnClickListener(v ->
                startActivity(new Intent(this, CrashTestActivity.class)));
    }

    private void requestRuntimePermissions() {
        java.util.List<String> permissions = new java.util.ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT);
        }
        if (!permissions.isEmpty()) {
            permissionLauncher.launch(permissions.toArray(new String[0]));
        }
    }
}
