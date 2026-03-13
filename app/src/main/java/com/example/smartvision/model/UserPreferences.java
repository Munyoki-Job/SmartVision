package com.example.smartvision.model;

public class UserPreferences {

    private int brightnessMin;
    private int brightnessMax;
    private int breakIntervalMin;
    private float proximityThreshold;
    private String colorTempMode;

    public UserPreferences() {
        // Default safe values
        brightnessMin = 80;
        brightnessMax = 255;
        breakIntervalMin = 1;
        proximityThreshold = 5.0f;
        colorTempMode = "NORMAL";
    }

    // Getters
    public int getBrightnessMin() {
        return brightnessMin;
    }

    public int getBrightnessMax() {
        return brightnessMax;
    }

    public int getBreakIntervalMin() {
        return breakIntervalMin;
    }

    public float getProximityThreshold() {
        return proximityThreshold;
    }

    public String getColorTempMode() {
        return colorTempMode;
    }

    // Setters
    public void setBrightnessMin(int brightnessMin) {
        this.brightnessMin = brightnessMin;
    }

    public void setBrightnessMax(int brightnessMax) {
        this.brightnessMax = brightnessMax;
    }

    public void setBreakIntervalMin(int breakIntervalMin) {
        this.breakIntervalMin = breakIntervalMin;
    }

    public void setProximityThreshold(float proximityThreshold) {
        this.proximityThreshold = proximityThreshold;
    }

    public void setColorTempMode(String colorTempMode) {
        this.colorTempMode = colorTempMode;
    }

    public boolean isValid() {
        return brightnessMin >= 0 &&
                brightnessMax <= 255 &&
                brightnessMin < brightnessMax &&
                breakIntervalMin > 0 &&
                proximityThreshold >= 0;
    }
}