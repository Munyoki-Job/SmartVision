package com.example.smartvision.model;

public class DecisionResult {

    private int recommendedBrightness;
    private String recommendedColorMode;
    private boolean sendBreakReminder;
    private String alertMessage;
    private float eyeStrainScore;

    public DecisionResult() {
        sendBreakReminder = false;
        alertMessage = "";
    }

    // Getters
    public int getRecommendedBrightness() {
        return recommendedBrightness;
    }

    public String getRecommendedColorMode() {
        return recommendedColorMode;
    }

    public boolean isSendBreakReminder() {
        return sendBreakReminder;
    }

    public String getAlertMessage() {
        return alertMessage;
    }

    public float getEyeStrainScore() {
        return eyeStrainScore;
    }

    // Setters
    public void setRecommendedBrightness(int recommendedBrightness) {
        this.recommendedBrightness = recommendedBrightness;
    }

    public void setRecommendedColorMode(String recommendedColorMode) {
        this.recommendedColorMode = recommendedColorMode;
    }

    public void setSendBreakReminder(boolean sendBreakReminder) {
        this.sendBreakReminder = sendBreakReminder;
    }

    public void setAlertMessage(String alertMessage) {
        this.alertMessage = alertMessage;
    }

    public void setEyeStrainScore(float eyeStrainScore) {
        this.eyeStrainScore = eyeStrainScore;
    }

    public boolean hasAction() {
        return sendBreakReminder ||
                alertMessage != null && !alertMessage.isEmpty() ||
                recommendedBrightness > 0;
    }
}