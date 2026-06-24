package com.dailydrive.app.ui.parking;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dailydrive.app.R;
import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.local.entity.ParkingEntry;
import com.dailydrive.app.util.MapIntentHelper;
import com.dailydrive.app.worker.ParkingLogWorker;
import com.dailydrive.app.worker.SmartParkingWorker;
import com.google.android.material.button.MaterialButton;

import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;


public class ParkingFragment extends Fragment {

    private TextView tvParkingStatus;
    private TextView tvLatestLabel;
    private TextView tvLatestParking;
    private TextView tvLatestApproxNote;
    private View latestActions;
    private MaterialButton btnLatestOpenMap;
    private MaterialButton btnLatestDirections;
    private TextView tvNoSaved;
    private RecyclerView rvParkingEntries;

    private ParkingEntryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_parking, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvParkingStatus = view.findViewById(R.id.tvParkingStatus);
        tvLatestLabel = view.findViewById(R.id.tvLatestLabel);
        tvLatestParking = view.findViewById(R.id.tvLatestParking);
        tvLatestApproxNote = view.findViewById(R.id.tvLatestApproxNote);
        latestActions = view.findViewById(R.id.latestActions);
        btnLatestOpenMap = view.findViewById(R.id.btnLatestOpenMap);
        btnLatestDirections = view.findViewById(R.id.btnLatestDirections);
        tvNoSaved = view.findViewById(R.id.tvNoSaved);
        rvParkingEntries = view.findViewById(R.id.rvParkingEntries);

        MaterialButton btnSaveParking = view.findViewById(R.id.btnSaveParking);
        MaterialButton btnRunSmartParking = view.findViewById(R.id.btnRunSmartParking);

        adapter = new ParkingEntryAdapter();
        rvParkingEntries.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvParkingEntries.setAdapter(adapter);
        rvParkingEntries.setNestedScrollingEnabled(false);

        btnSaveParking.setOnClickListener(v -> {
            if (hasLocationPermission()) {
                ParkingLogWorker.enqueue(requireContext());
                tvParkingStatus.setText("Status: Saving — capturing your latest location offline.");
            } else {
                tvParkingStatus.setText("Status: Location permission is required to save parking.");
            }
        });

        btnRunSmartParking.setOnClickListener(v -> {
            SmartParkingWorker.schedulePeriodic(requireContext());
            tvParkingStatus.setText("Status: SmartParking weekly learning scheduled.");
        });

        observeParking();
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void observeParking() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        db.parkingDao().getAllEntries().observe(getViewLifecycleOwner(), entries -> {
            if (entries == null || entries.isEmpty()) {
                tvLatestLabel.setText("Latest parking");
                tvLatestParking.setText("No parking entries yet. Disconnect from car Bluetooth or tap Save Parking Now.");
                tvLatestApproxNote.setVisibility(View.GONE);
                latestActions.setVisibility(View.GONE);
                tvNoSaved.setVisibility(View.VISIBLE);
                adapter.setEntries(null);
                return;
            }

            final ParkingEntry latest = entries.get(0);
            bindLatest(latest);

            tvNoSaved.setVisibility(View.GONE);
            adapter.setEntries(entries);
        });
    }

    private void bindLatest(final ParkingEntry latest) {
        String label = latest.getLabel();
        tvLatestLabel.setText((label == null || label.trim().isEmpty()) ? "Latest parking" : label);

        String captured = DateFormat.getDateTimeInstance().format(new Date(latest.getCapturedAtMillis()));
        String details = String.format(Locale.US,
                "Latitude: %.6f\nLongitude: %.6f\nAccuracy: %.0f m\nSaved: %s\nType: %s",
                latest.getLatitude(), latest.getLongitude(),
                latest.getAccuracyMeters(), captured,
                latest.isApproximate() ? "Approximate" : "GPS");
        tvLatestParking.setText(details);

        tvLatestApproxNote.setVisibility(latest.isApproximate() ? View.VISIBLE : View.GONE);

        latestActions.setVisibility(View.VISIBLE);
        btnLatestOpenMap.setOnClickListener(v ->
                MapIntentHelper.openMap(requireContext(),
                        latest.getLatitude(), latest.getLongitude(), label));
        btnLatestDirections.setOnClickListener(v ->
                MapIntentHelper.openDirections(requireContext(),
                        latest.getLatitude(), latest.getLongitude()));
    }
}
