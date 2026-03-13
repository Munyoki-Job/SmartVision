package com.example.smartvision.sensor;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

import com.example.smartvision.model.SensorData;

public class SensorController {

    private final SensorManager sensorManager;
    private Sensor lightSensor;
    private Sensor proximitySensor;

    private float lastAmbientLight = -1;
    private float lastProximity = -1;

    public SensorController(Context context) {
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);

        if (sensorManager != null) {
            lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
            proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        }
    }

    private final SensorEventListener lightListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            lastAmbientLight = event.values[0];
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) { }
    };

    private final SensorEventListener proximityListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            lastProximity = event.values[0];
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) { }
    };

    public void start() {
        if (sensorManager == null) return;

        if (lightSensor != null) {
            sensorManager.registerListener(lightListener, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }

        if (proximitySensor != null) {
            sensorManager.registerListener(proximityListener, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    public void stop() {
        if (sensorManager == null) return;
        sensorManager.unregisterListener(lightListener);
        sensorManager.unregisterListener(proximityListener);
    }

    // Build a SensorData snapshot
    public SensorData collectSensorData(int screenTimeMinutes) {
        SensorData data = new SensorData();
        data.setAmbientLight(lastAmbientLight < 0 ? 0 : lastAmbientLight);
        data.setProximity(lastProximity < 0 ? 0 : lastProximity);
        data.setScreenTimeMinutes(screenTimeMinutes);
        return data;
    }

    public boolean hasLightSensor() {
        return lightSensor != null;
    }

    public boolean hasProximitySensor() {
        return proximitySensor != null;
    }
}