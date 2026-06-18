package com.dailydrive.app.util;

public final class DesignSystem {

    private DesignSystem() {}

    public static final class Color {
        public static final String PRIMARY = "#4F46E5";
        public static final String PRIMARY_VARIANT  = "#4338CA";
        public static final String PRIMARY_CONTAINER = "#EEF2FF";
        public static final String ACCENT = "#818CF8";
        public static final String SUCCESS = "#34D399";
        public static final String WARNING = "#FBBF24";
        public static final String ERROR   = "#F87171";
        public static final String INFO    = "#60A5FA";
        public static final String BACKGROUND  = "#0E0E10";   // dark screen bg
        public static final String SURFACE    = "#1C1C22";   // card surface
        public static final String SURFACE_VARIANT  = "#111827";   // nested surface
        public static final String ON_BACKGROUND   = "#F1F5F9";   // primary text
        public static final String TEXT_SECONDARY   = "#94A3B8";   // labels, subtitles

        // Feature icon backgrounds
        public static final String ICON_BG_PARKING  = "#E6F1FB";
        public static final String ICON_FG_PARKING  = "#185FA5";
        public static final String ICON_BG_CRASH    = "#FCEBEB";
        public static final String ICON_FG_CRASH    = "#A32D2D";
        public static final String ICON_BG_FUEL     = "#FAEEDA";
        public static final String ICON_FG_FUEL     = "#854F0B";
        public static final String ICON_BG_MAINT    = "#EAF3DE";
        public static final String ICON_FG_MAINT    = "#3B6D11";
        public static final String ICON_BG_TRIP     = "#EEEDFE";
        public static final String ICON_FG_TRIP     = "#534AB7";
    }

    public static final class Dimen {
        public static final int SCREEN_PADDING_H     = 16;   // screen horizontal padding
        public static final int SCREEN_PADDING_V     = 16;   // screen vertical padding
        public static final int CARD_PADDING         = 16;   // inner card padding
        public static final int CARD_CORNER_RADIUS   = 16;   // outer card corners dp
        public static final int INNER_CORNER_RADIUS  = 12;   // nested card corners dp
        public static final int SPACING_4            = 4;
        public static final int SPACING_8            = 8;
        public static final int SPACING_12           = 12;
        public static final int SPACING_16           = 16;
        public static final int SPACING_24           = 24;
        public static final int SPACING_32           = 32;
        public static final int STATUS_DOT_SIZE      = 8;    // worker status dot dp
        public static final int ICON_SM              = 18;
        public static final int ICON_MD              = 24;
        public static final int ICON_LG              = 32;
        public static final int BOTTOM_NAV_HEIGHT    = 64;
    }

    public static final class TextSize {
        public static final int DISPLAY_LARGE    = 28;   // hero numbers
        public static final int HEADLINE_MEDIUM  = 22;   // screen titles
        public static final int TITLE_LARGE      = 18;   // section headings
        public static final int TITLE_MEDIUM     = 15;   // card titles
        public static final int BODY_LARGE       = 16;   // primary body
        public static final int BODY_MEDIUM      = 14;   // secondary body
        public static final int LABEL_SMALL      = 11;   // all-caps labels
        public static final int MONO             = 12;   // GPS coords, sensor values
    }

    public static final class WorkerStatus {
        public static final String RUNNING   = "Uploading…";
        public static final String FAILED    = "Upload failed — will retry";
        public static final String SUCCEEDED = "Uploaded ✓";
        public static final String ENQUEUED  = "Queued";
        public static final String IDLE      = "Idle";
    }

    public static final class ChannelName {
        public static final String CRASH_DETECTOR = "Crash Detector";
        public static final String MAINTENANCE  = "Maintenance Reminders";
        public static final String GEOFENCE   = "Parking Proximity";
        public static final String SYNC   = "Background Sync";
    }
}
