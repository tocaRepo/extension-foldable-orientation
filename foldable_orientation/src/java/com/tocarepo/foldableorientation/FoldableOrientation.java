package com.tocarepo.foldableorientation;

import android.app.Activity;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;
import android.view.WindowMetrics;

public final class FoldableOrientation implements ComponentCallbacks, DisplayManager.DisplayListener {
    private static final String TAG = "FoldableOrientation";
    private static final int MIN_LARGE_DISPLAY_DP = 600;

    private final Activity activity;
    private final DisplayManager displayManager;

    // Accessed only on the Android UI thread.
    private boolean listening;

    public static FoldableOrientation attach(Activity activity) {
        FoldableOrientation controller = new FoldableOrientation(activity);
        activity.runOnUiThread(controller::start);
        return controller;
    }

    private FoldableOrientation(Activity activity) {
        this.activity = activity;
        this.displayManager = (DisplayManager) activity.getSystemService(Context.DISPLAY_SERVICE);
    }

    public void refresh() {
        activity.runOnUiThread(this::updateOrientation);
    }

    public void detach() {
        activity.runOnUiThread(this::stop);
    }

    private void start() {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        activity.registerComponentCallbacks(this);
        if (displayManager != null) {
            displayManager.registerDisplayListener(this, null);
        }
        listening = true;
        updateOrientation();
    }

    private void stop() {
        if (!listening) {
            return;
        }
        listening = false;
        if (displayManager != null) {
            displayManager.unregisterDisplayListener(this);
        }
        activity.unregisterComponentCallbacks(this);
    }

    private void updateOrientation() {
        if (!listening || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        int orientation = shortSideDp() >= MIN_LARGE_DISPLAY_DP
                ? ActivityInfo.SCREEN_ORIENTATION_FULL_USER
                : ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT;
        if (activity.getRequestedOrientation() == orientation) {
            return;
        }

        try {
            activity.setRequestedOrientation(orientation);
        } catch (IllegalStateException exception) {
            Log.w(TAG, "Android declined the orientation request", exception);
        }
    }

    @SuppressWarnings("deprecation")
    private float shortSideDp() {
        WindowManager windowManager = activity.getWindowManager();
        if (windowManager == null) {
            return 0;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // The maximum bounds describe this display even in split-screen.
            WindowMetrics metrics = windowManager.getMaximumWindowMetrics();
            Rect bounds = metrics.getBounds();
            float density = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
                    ? metrics.getDensity()
                    : activity.getResources().getDisplayMetrics().density;
            return density > 0 ? Math.min(bounds.width(), bounds.height()) / density : 0;
        }

        Display display = windowManager.getDefaultDisplay();
        if (display == null || !display.isValid()) {
            return 0;
        }
        DisplayMetrics metrics = new DisplayMetrics();
        display.getRealMetrics(metrics);
        return metrics.density > 0 ? Math.min(metrics.widthPixels, metrics.heightPixels) / metrics.density : 0;
    }

    @Override
    public void onConfigurationChanged(Configuration configuration) {
        refresh();
    }

    @Override
    public void onLowMemory() {
    }

    @Override
    public void onDisplayAdded(int displayId) {
        updateOrientation();
    }

    @Override
    public void onDisplayChanged(int displayId) {
        updateOrientation();
    }

    @Override
    public void onDisplayRemoved(int displayId) {
        updateOrientation();
    }
}
