package com.dailydrive.app.worker;

import android.app.NotificationManager;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.dailydrive.app.R;
import com.dailydrive.app.data.local.dao.MaintenanceDao;
import com.dailydrive.app.data.local.database.AppDatabase;
import com.dailydrive.app.data.local.entity.MaintenanceReminder;
import com.dailydrive.app.data.local.entity.ReminderType;
import com.dailydrive.app.util.AppConstants;

import java.util.List;

public class MaintenanceCheckWorker extends Worker {

    public MaintenanceCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        MaintenanceDao dao = db.maintenanceDao();
        List<MaintenanceReminder> reminders = dao.getActiveReminders();

        for (MaintenanceReminder reminder : reminders) {
            if (reminder.getType() == ReminderType.KM_BASED
                    && reminder.getDueKm() != null
                    && reminder.getCurrentKm() >= reminder.getDueKm()) {
                showNotification(reminder);
            }
        }

        return Result.success();
    }

    private void showNotification(MaintenanceReminder reminder) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                getApplicationContext(),
                AppConstants.CHANNEL_MAINTENANCE
        )
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(reminder.getTitle())
                .setContentText("Maintenance required.")
                .setAutoCancel(true);

        NotificationManager manager = (NotificationManager) getApplicationContext()
                .getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(AppConstants.NOTIF_ID_MAINTENANCE_BASE + reminder.getId(), builder.build());
        }
    }
}
