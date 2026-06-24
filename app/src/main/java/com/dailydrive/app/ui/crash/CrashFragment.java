package com.dailydrive.app.ui.crash;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.WorkInfo;

import com.dailydrive.app.R;
import com.dailydrive.app.util.AppConstants;
import com.dailydrive.app.util.TripSaverManager;

public class CrashFragment extends Fragment {

    private CrashViewModel viewModel;
    private CrashEventsAdapter adapter;

    private View viewStatusDot;
    private TextView tvServiceStatus;
    private TextView tvUploadStatus;
    private TextView tvGForce;
    private TextView tvNoEvents;
    private Button btnToggleService;
    private CardView cardTripSaver;
    private RecyclerView rvCrashEvents;

    private final BroadcastReceiver tripSaverReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null) {
                return;
            }

            if (TripSaverManager.ACTION_TRIP_SAVER_CHANGED.equals(intent.getAction())) {
                boolean active = intent.getBooleanExtra(
                        TripSaverManager.EXTRA_TRIP_SAVER_ACTIVE,
                        false
                );

                updateTripSaverBanner(active);
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View root = inflater.inflate(R.layout.fragment_crash, container, false);

        viewModel = new ViewModelProvider(this).get(CrashViewModel.class);

        bindViews(root);
        setupRecyclerView();
        setupToggleButton();
        observeViewModel();

        TripSaverManager.evaluateAndApply(requireContext());
        updateTripSaverBanner(TripSaverManager.isTripSaverActive(requireContext()));
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.refreshServiceState();
    }

    @Override
    public void onStart() {
        super.onStart();

        IntentFilter filter = new IntentFilter(TripSaverManager.ACTION_TRIP_SAVER_CHANGED);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requireContext().registerReceiver(
                    tripSaverReceiver,
                    filter,
                    Context.RECEIVER_NOT_EXPORTED
            );
        } else {
            requireContext().registerReceiver(tripSaverReceiver, filter);
        }

        TripSaverManager.evaluateAndApply(requireContext());
        updateTripSaverBanner(TripSaverManager.isTripSaverActive(requireContext()));    }

    @Override
    public void onStop() {
        super.onStop();

        try {
            requireContext().unregisterReceiver(tripSaverReceiver);
        } catch (IllegalArgumentException ignored) {
        }
    }

    private void bindViews(View root) {
        viewStatusDot = root.findViewById(R.id.viewStatusDot);
        tvServiceStatus = root.findViewById(R.id.tvServiceStatus);
        tvUploadStatus = root.findViewById(R.id.tvUploadStatus);
        tvGForce = root.findViewById(R.id.tvGForce);
        tvNoEvents = root.findViewById(R.id.tvNoEvents);
        btnToggleService = root.findViewById(R.id.btnToggleService);
        cardTripSaver = root.findViewById(R.id.cardTripSaver);
        rvCrashEvents = root.findViewById(R.id.rvCrashEvents);
    }

    private void setupRecyclerView() {
        adapter = new CrashEventsAdapter();
        rvCrashEvents.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCrashEvents.setAdapter(adapter);
        rvCrashEvents.setNestedScrollingEnabled(false);
    }

    private void setupToggleButton() {
        btnToggleService.setOnClickListener(v -> {
            Boolean running = viewModel.getServiceRunning().getValue();

            if (Boolean.TRUE.equals(running)) {
                viewModel.stopService();
            } else {
                viewModel.startService();
            }
        });
    }

    private void observeViewModel() {

        viewModel.getServiceRunning().observe(getViewLifecycleOwner(), running -> {
            btnToggleService.setText(Boolean.TRUE.equals(running)
                    ? R.string.stop_detector
                    : R.string.start_detector);

            viewStatusDot.setBackgroundResource(Boolean.TRUE.equals(running)
                    ? R.drawable.bg_dot_green
                    : R.drawable.bg_dot_gray);

            tvServiceStatus.setText(Boolean.TRUE.equals(running)
                    ? R.string.service_active
                    : R.string.service_stopped);
        });

        viewModel.getAccelerometerReading().observe(getViewLifecycleOwner(), g -> {
            tvGForce.setText(String.format("%.2f G", g));

            int colour;
            if (g >= AppConstants.CRASH_THRESHOLD_G) {
                colour = ContextCompat.getColor(requireContext(), R.color.colorError);
            } else if (g >= AppConstants.CRASH_THRESHOLD_G * 0.75f) {
                colour = ContextCompat.getColor(requireContext(), R.color.colorWarning);
            } else {
                colour = ContextCompat.getColor(requireContext(), R.color.colorSuccess);
            }

            tvGForce.setTextColor(colour);
        });

        viewModel.getRecentEvents().observe(getViewLifecycleOwner(), events -> {
            adapter.submitList(events);

            tvNoEvents.setVisibility(events == null || events.isEmpty()
                    ? View.VISIBLE
                    : View.GONE);
        });

        viewModel.getWorkerStatus().observe(getViewLifecycleOwner(), workInfos -> {
            if (workInfos == null || workInfos.isEmpty()) {
                tvUploadStatus.setText(R.string.idle);
                return;
            }

            WorkInfo.State state = workInfos.get(0).getState();

            switch (state) {
                case RUNNING:
                    tvUploadStatus.setText(R.string.uploading);
                    break;

                case FAILED:
                    tvUploadStatus.setText(R.string.upload_failed);
                    break;

                case SUCCEEDED:
                    tvUploadStatus.setText(R.string.uploaded);
                    break;

                case ENQUEUED:
                    tvUploadStatus.setText(R.string.queued);
                    break;

                default:
                    tvUploadStatus.setText(R.string.idle);
                    break;
            }
        });
    }

    private void updateTripSaverBanner(boolean active) {
        if (cardTripSaver == null) {
            return;
        }

        cardTripSaver.setVisibility(active ? View.VISIBLE : View.GONE);
    }
}