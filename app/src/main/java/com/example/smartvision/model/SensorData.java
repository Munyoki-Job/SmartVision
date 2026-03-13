package com.example.smartvision.model;

public class SensorData {

    private float ambientLight;
    private float proximity;
    private int screenTimeMinutes;
    private long timestamp;

    public SensorData() {
        this.timestamp = System.currentTimeMillis();
    }

    // Getters
    public float getAmbientLight() {
        return ambientLight;
    }

    public float getProximity() {
        return proximity;
    }

    public int getScreenTimeMinutes() {
        return screenTimeMinutes;
    }

    public long getTimestamp() {
        return timestamp;
    }

    // Setters
    public void setAmbientLight(float ambientLight) {
        this.ambientLight = ambientLight;
    }

    public void setProximity(float proximity) {
        this.proximity = proximity;
    }

    public void setScreenTimeMinutes(int screenTimeMinutes) {
        this.screenTimeMinutes = screenTimeMinutes;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isValid() {
        return ambientLight >= 0 &&
                proximity >= 0 &&
                screenTimeMinutes >= 0;
    }
}