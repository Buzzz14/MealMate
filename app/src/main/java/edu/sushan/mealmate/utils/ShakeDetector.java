package edu.sushan.mealmate.utils;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public class ShakeDetector implements SensorEventListener {

    private static final float SHAKE_THRESHOLD = 3.25f; // Minimum acceleration to consider a shake
    private static final int MIN_TIME_BETWEEN_SHAKES = 1000; // Minimum time between consecutive shakes (in ms)

    private OnShakeListener listener;
    private long lastShakeTime; // Stores timestamp of last shake event

    // Stores last recorded accelerometer values
    private float lastX = -1.0f, lastY = -1.0f, lastZ = -1.0f;

    // Interface to notify when a shake is detected
    public interface OnShakeListener {
        void onShake();
    }

    // Sets the shake event listener
    public void setOnShakeListener(OnShakeListener listener) {
        this.listener = listener;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (listener != null) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            // Initialize last known values if they haven't been set yet
            if (lastX == -1.0f && lastY == -1.0f && lastZ == -1.0f) {
                lastX = x;
                lastY = y;
                lastZ = z;
                return;
            }

            // Calculate change in acceleration for each axis
            float deltaX = Math.abs(lastX - x);
            float deltaY = Math.abs(lastY - y);
            float deltaZ = Math.abs(lastZ - z);

            // Check if the movement exceeds the shake threshold and if enough time has passed since last shake
            if (((deltaX > SHAKE_THRESHOLD && deltaY > SHAKE_THRESHOLD) ||
                    (deltaX > SHAKE_THRESHOLD && deltaZ > SHAKE_THRESHOLD) ||
                    (deltaY > SHAKE_THRESHOLD && deltaZ > SHAKE_THRESHOLD))
                    && System.currentTimeMillis() - lastShakeTime > MIN_TIME_BETWEEN_SHAKES) {

                lastShakeTime = System.currentTimeMillis(); // Update last shake time
                listener.onShake(); // Notify listener about the shake event
            }

            // Update last recorded accelerometer values
            lastX = x;
            lastY = y;
            lastZ = z;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used but required to implement SensorEventListener
    }
}
