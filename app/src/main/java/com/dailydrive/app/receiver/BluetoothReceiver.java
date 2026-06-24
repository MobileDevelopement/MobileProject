package com.dailydrive.app.receiver;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.dailydrive.app.util.AppConstants;
import com.dailydrive.app.worker.ParkingLogWorker;

public class BluetoothReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        if (!BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(intent.getAction())) return;

        String configuredAddress = getConfiguredCarAddress(context);
        if (configuredAddress != null && !configuredAddress.trim().isEmpty()) {
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            if (device == null || device.getAddress() == null || !configuredAddress.equalsIgnoreCase(device.getAddress())) {
                return;
            }
        }

        ParkingLogWorker.enqueue(context);
    }

    private String getConfiguredCarAddress(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("dailydrive_prefs", Context.MODE_PRIVATE);
        return prefs.getString(AppConstants.PREF_CAR_BLUETOOTH_ADDRESS, null);
    }
}
