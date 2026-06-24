package com.dailydrive.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.dailydrive.app.ui.fuel.FuelFragment;
import com.dailydrive.app.ui.parking.ParkingFragment;
import com.dailydrive.app.util.InsetsUtil;


public class FeatureHostActivity extends AppCompatActivity {

    public static final String EXTRA_FEATURE = "extra_feature";
    public static final String FEATURE_PARKING = "parking";
    public static final String FEATURE_FUEL = "fuel";

    public static Intent intentFor(Context context, String feature) {
        Intent intent = new Intent(context, FeatureHostActivity.class);
        intent.putExtra(EXTRA_FEATURE, feature);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feature_host);

        InsetsUtil.applyTopInset(findViewById(R.id.headerBar));

        TextView title = findViewById(R.id.tvHeaderTitle);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        String feature = getIntent() != null
                ? getIntent().getStringExtra(EXTRA_FEATURE)
                : FEATURE_PARKING;

        Fragment fragment;
        if (FEATURE_FUEL.equals(feature)) {
            title.setText("Fuel");
            fragment = new FuelFragment();
        } else {
            title.setText("Parking");
            fragment = new ParkingFragment();
        }

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
        }
    }
}
