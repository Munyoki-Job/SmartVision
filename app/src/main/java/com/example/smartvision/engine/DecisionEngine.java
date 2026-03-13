package com.example.smartvision.engine;

import com.example.smartvision.model.DecisionResult;
import com.example.smartvision.model.SensorData;
import com.example.smartvision.model.UserPreferences;

public class DecisionEngine {

    public DecisionResult analyze(SensorData data, UserPreferences prefs) {

        DecisionResult result = new DecisionResult();
        float strainScore = 0;

        // 1) Ambient light check
        if (data.getAmbientLight() < prefs.getBrightnessMin()) {
            result.setRecommendedBrightness(prefs.getBrightnessMin());
            strainScore += 1;
        }

        // 2) Screen time check
        if (data.getScreenTimeMinutes() > prefs.getBreakIntervalMin()) {
            result.setSendBreakReminder(true);
            result.setAlertMessage("Time to take a break to reduce eye strain.");
            strainScore += 1;
        }

        // 3) Proximity check
        if (data.getProximity() < prefs.getProximityThreshold()) {
            result.setAlertMessage("Device is too close to your eyes.");
            strainScore += 1;
        }

        // Store score
        result.setEyeStrainScore(strainScore);

        return result;
    }
}