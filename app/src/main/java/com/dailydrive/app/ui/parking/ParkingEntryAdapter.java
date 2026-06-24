package com.dailydrive.app.ui.parking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dailydrive.app.R;
import com.dailydrive.app.data.local.entity.ParkingEntry;
import com.dailydrive.app.util.MapIntentHelper;
import com.google.android.material.button.MaterialButton;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class ParkingEntryAdapter extends RecyclerView.Adapter<ParkingEntryAdapter.ViewHolder> {

    private List<ParkingEntry> entries = new ArrayList<>();

    public void setEntries(List<ParkingEntry> list) {
        entries = list == null ? new ArrayList<>() : list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_parking_entry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final ParkingEntry entry = entries.get(position);

        String label = entry.getLabel();
        holder.label.setText((label == null || label.trim().isEmpty()) ? "Parked car" : label);

        String captured = DateFormat.getDateTimeInstance()
                .format(new Date(entry.getCapturedAtMillis()));

        String details = String.format(Locale.US,
                "%.6f, %.6f\nAccuracy: %.0f m\nSaved: %s",
                entry.getLatitude(), entry.getLongitude(),
                entry.getAccuracyMeters(), captured);
        holder.details.setText(details);

        holder.approx.setVisibility(entry.isApproximate() ? View.VISIBLE : View.GONE);

        holder.openMap.setOnClickListener(v ->
                MapIntentHelper.openMap(v.getContext(),
                        entry.getLatitude(), entry.getLongitude(), label));

        holder.directions.setOnClickListener(v ->
                MapIntentHelper.openDirections(v.getContext(),
                        entry.getLatitude(), entry.getLongitude()));
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView label;
        final TextView details;
        final TextView approx;
        final MaterialButton openMap;
        final MaterialButton directions;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            label = itemView.findViewById(R.id.tvItemLabel);
            details = itemView.findViewById(R.id.tvItemDetails);
            approx = itemView.findViewById(R.id.tvItemApprox);
            openMap = itemView.findViewById(R.id.btnItemOpenMap);
            directions = itemView.findViewById(R.id.btnItemDirections);
        }
    }
}
