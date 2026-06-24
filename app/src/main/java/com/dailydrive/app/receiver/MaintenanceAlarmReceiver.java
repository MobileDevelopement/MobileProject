package com.dailydrive.app.receiver;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import com.dailydrive.app.R;
import com.dailydrive.app.util.AppConstants;
import com.dailydrive.app.util.MaintenanceWorkHelper;

public class MaintenanceAlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");
        if (title == null) title = "Maintenance Reminder";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, AppConstants.CHANNEL_MAINTENANCE)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText("Maintenance reminder is due.")
                .setAutoCancel(true);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(AppConstants.NOTIF_ID_MAINTENANCE_BASE, builder.build());
        }

        MaintenanceWorkHelper.enqueueSync(context);
    }
}
