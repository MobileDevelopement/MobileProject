package com.dailydrive.app.ui.crash;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.dailydrive.app.R;
import com.dailydrive.app.data.local.entity.CrashEvent;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * CrashEventsAdapter — Alaa
 * ListAdapter with DiffUtil for efficient RecyclerView updates from LiveData.
 */
public class CrashEventsAdapter extends ListAdapter<CrashEvent, CrashEventsAdapter.CrashViewHolder> {

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd MMM yyyy · HH:mm:ss", Locale.getDefault());

    public CrashEventsAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public CrashViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_crash_event, parent, false);
        return new CrashViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CrashViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class CrashViewHolder extends RecyclerView.ViewHolder {

        private final TextView  tvCrashTime;
        private final TextView  tvPeakG;
        private final TextView  tvLocation;
        private final ImageView ivUploadStatus;

        CrashViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCrashTime    = itemView.findViewById(R.id.tvCrashTime);
            tvPeakG        = itemView.findViewById(R.id.tvPeakG);
            tvLocation     = itemView.findViewById(R.id.tvLocation);
            ivUploadStatus = itemView.findViewById(R.id.ivUploadStatus);
        }

        void bind(CrashEvent event) {
            tvCrashTime.setText(dateFormat.format(new Date(event.detectedAtMillis)));
            tvPeakG.setText(String.format(Locale.getDefault(), "%.2f G", event.peakAccelerationG));

            if (event.latitude != null && event.longitude != null) {
                tvLocation.setText(String.format(Locale.getDefault(),
                        "%.5f, %.5f", event.latitude, event.longitude));
            } else {
                tvLocation.setText(itemView.getContext().getString(R.string.no_gps));
            }

            ivUploadStatus.setImageResource(
                    event.uploadedToServer ? R.drawable.ic_cloud_done : R.drawable.ic_cloud_pending
            );
        }
    }

    private static final DiffUtil.ItemCallback<CrashEvent> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<CrashEvent>() {
                @Override
                public boolean areItemsTheSame(@NonNull CrashEvent o, @NonNull CrashEvent n) {
                    return o.id == n.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull CrashEvent o, @NonNull CrashEvent n) {
                    return o.id == n.id
                            && o.uploadedToServer == n.uploadedToServer
                            && o.peakAccelerationG == n.peakAccelerationG;
                }
            };
}
