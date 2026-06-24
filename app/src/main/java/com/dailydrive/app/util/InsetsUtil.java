package com.dailydrive.app.util;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


public final class InsetsUtil {

    private InsetsUtil() { }

    public static void applyTopInset(final View view) {
        if (view == null) return;
        final int basePaddingTop = view.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(
                    v.getPaddingLeft(),
                    basePaddingTop + bars.top,
                    v.getPaddingRight(),
                    v.getPaddingBottom());
            return insets;
        });
        ViewCompat.requestApplyInsets(view);
    }

    public static void applyTopAndBottomInset(final View view) {
        if (view == null) return;
        final int basePaddingTop = view.getPaddingTop();
        final int basePaddingBottom = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(
                    v.getPaddingLeft(),
                    basePaddingTop + bars.top,
                    v.getPaddingRight(),
                    basePaddingBottom + bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(view);
    }
}
