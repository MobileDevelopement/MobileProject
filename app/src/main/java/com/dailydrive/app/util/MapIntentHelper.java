package com.dailydrive.app.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import java.util.Locale;


public final class MapIntentHelper {

    private MapIntentHelper() { }


    public static void openMap(Context context, double lat, double lon, String label) {
        if (context == null) return;
        String marker = (label == null || label.trim().isEmpty()) ? "Parked Car" : label;
        String uri = String.format(Locale.US,
                "geo:%f,%f?q=%f,%f(%s)", lat, lon, lat, lon, Uri.encode(marker));

        if (tryStart(context, uri)) return;

        String plain = String.format(Locale.US, "geo:%f,%f?q=%f,%f", lat, lon, lat, lon);
        if (tryStart(context, plain)) return;

        Toast.makeText(context, "No maps app found to open this location.",
                Toast.LENGTH_SHORT).show();
    }


    public static void openDirections(Context context, double lat, double lon) {
        if (context == null) return;

        String navUri = String.format(Locale.US, "google.navigation:q=%f,%f", lat, lon);
        if (tryStart(context, navUri)) return;

        String geoUri = String.format(Locale.US, "geo:%f,%f?q=%f,%f", lat, lon, lat, lon);
        if (tryStart(context, geoUri)) return;

        Toast.makeText(context, "No maps app found to open this location.",
                Toast.LENGTH_SHORT).show();
    }

    private static boolean tryStart(Context context, String uri) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException e) {
            return false;
        }
    }
}
