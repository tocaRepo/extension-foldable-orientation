package com.tocarepo.foldableorientation;

import android.app.Activity;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.util.Log;
import android.view.Display;

public final class FoldableOrientation implements ComponentCallbacks, DisplayManager.DisplayListener {
    private static final String TAG = "FoldableOrientation";
    private static final int MIN_LARGE_DISPLAY_DP = 600;
    private static final int RELEASED_ORIENTATION = ActivityInfo.SCREEN_ORIENTATION_FULL_USER;

    private final Activity activity;
    private final Context application;
    private final DisplayManager displayManager;

    // Accessed only on the Android UI thread.
    private boolean listening;
    private boolean orientationReleased;
    private int originalOrientation;

    public static FoldableOrientation attach(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R
                || !activity.getPackageManager().hasSystemFeature(PackageManager.FEATURE_SENSOR_HINGE_ANGLE)) {
            return null;
        }

        Context application = activity.getApplicationContext();
        DisplayManager displayManager = application.getSystemService(DisplayManager.class);
        if (displayManager == null) {
            return null;
        }

        FoldableOrientation controller = new FoldableOrientation(activity, application, displayManager);
        activity.runOnUiThread(controller::start);
        return controller;
    }

    private FoldableOrientation(Activity activity, Context application, DisplayManager displayManager) {
        this.activity = activity;
        this.application = application;
        this.displayManager = displayManager;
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
        originalOrientation = activity.getRequestedOrientation();
        application.registerComponentCallbacks(this);
        displayManager.registerDisplayListener(this, null);
        listening = true;
        updateOrientation();
    }

    private void stop() {
        if (!listening) {
            return;
        }
        listening = false;
        displayManager.unregisterDisplayListener(this);
        application.unregisterComponentCallbacks(this);
        if (!activity.isFinishing() && !activity.isDestroyed()) {
            restoreOrientation();
        }
    }

    private void updateOrientation() {
        if (!listening || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!hasLargeDisplay()) {
            restoreOrientation();
        } else if (activity.getRequestedOrientation() != RELEASED_ORIENTATION) {
            orientationReleased = requestOrientation(RELEASED_ORIENTATION);
        }
    }

    private boolean hasLargeDisplay() {
        Display display = activity.getDisplay();
        if (display == null || !display.isValid()) {
            return false;
        }

        // The physical display mode still describes the panel while the game is letterboxed.
        Display.Mode mode = display.getMode();
        int shortSide = Math.min(mode.getPhysicalWidth(), mode.getPhysicalHeight());
        float density = application.createDisplayContext(display).getResources().getDisplayMetrics().density;
        return density > 0 && shortSide >= MIN_LARGE_DISPLAY_DP * density;
    }

    private void restoreOrientation() {
        if (orientationReleased && (activity.getRequestedOrientation() != RELEASED_ORIENTATION
                || requestOrientation(originalOrientation))) {
            orientationReleased = false;
        }
    }

    private boolean requestOrientation(int orientation) {
        try {
            activity.setRequestedOrientation(orientation);
            return true;
        } catch (IllegalStateException exception) {
            Log.w(TAG, "Android declined the orientation request", exception);
            return false;
        }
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
