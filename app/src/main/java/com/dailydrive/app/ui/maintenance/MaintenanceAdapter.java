package com.dailydrive.app.ui.maintenance;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dailydrive.app.R;
import com.dailydrive.app.data.local.entity.MaintenanceReminder;
import com.dailydrive.app.data.local.entity.ReminderType;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MaintenanceAdapter extends RecyclerView.Adapter<MaintenanceAdapter.ViewHolder> {

    private List<MaintenanceReminder> list = new ArrayList<>();

    public void setList(List<MaintenanceReminder> reminders) {
        list = reminders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reminder, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MaintenanceReminder reminder = list.get(position);
        holder.title.setText(reminder.getTitle());
        holder.type.setText(reminder.getType() == ReminderType.DATE_BASED ? "Date Reminder" : "KM Reminder");

        if (reminder.getType() == ReminderType.KM_BASED) {
            holder.value.setText("Due at " + reminder.getDueKm()
                    + " km · current " + reminder.getCurrentKm() + " km");
        } else if (reminder.getDueDateMillis() != null) {
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            holder.value.setText("Date: " + format.format(new Date(reminder.getDueDateMillis())));
        } else {
            holder.value.setText("No Date");
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, type, value;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtReminderTitle);
            type = itemView.findViewById(R.id.txtReminderType);
            value = itemView.findViewById(R.id.txtReminderValue);
        }
    }
}
