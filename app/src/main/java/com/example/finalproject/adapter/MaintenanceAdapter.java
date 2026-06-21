package com.example.finalproject.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.R;
import com.example.finalproject.entity.MaintenanceReminder;

import java.util.ArrayList;
import java.util.List;

public class MaintenanceAdapter extends RecyclerView.Adapter<MaintenanceAdapter.ViewHolder> {

    private List<MaintenanceReminder> list = new ArrayList<>();

    public void setList(List<MaintenanceReminder> reminders){
        list = reminders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reminder,parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        MaintenanceReminder reminder = list.get(position);

        holder.title.setText(reminder.getTitle());
        holder.type.setText(reminder.getType().toString());

        if(reminder.getDueKm()!=null){

            holder.value.setText("Due Km : "+reminder.getDueKm());

        }else{

            holder.value.setText("Date : "+reminder.getDueDateMillis());

        }

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder{

        TextView title,type,value;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            title=itemView.findViewById(R.id.txtReminderTitle);
            type=itemView.findViewById(R.id.txtReminderType);
            value=itemView.findViewById(R.id.txtReminderValue);

        }
    }

}