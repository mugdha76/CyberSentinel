package service;

import database.DBConnection;
import util.Constants;
import model.Alert;
import java.util.Random;

/**
 * DetectionEngine simulates and analyzes cyber activity to detect threats.
 */
public class DetectionEngine {
    private DBConnection db;
    private Random random;
    private java.util.Map<String, Integer> attemptCounts;
    private int bruteForceThreshold = 3;

    public DetectionEngine(DBConnection db) {
        this.db = db;
        this.random = new Random();
        this.attemptCounts = new java.util.HashMap<>();
    }

    public void setBruteForceThreshold(int threshold) {
        this.bruteForceThreshold = threshold;
    }

    private String extractIP(String activity) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\b(?:[0-9]{1,3}\\.){3}[0-9]{1,3}\\b");
        java.util.regex.Matcher matcher = pattern.matcher(activity);
        if (matcher.find()) {
            return matcher.group();
        }
        return "Unknown";
    }

    /**
     * Analyzes a raw activity string to categorize potential threats.
     * 
     * @param activity The raw string to analyze.
     * @return A DetectionResult containing the attack type and severity.
     */
    public Alert analyzeActivity(String activity) {
        String ipAddress = extractIP(activity);
        return analyzeActivity(activity, ipAddress);
    }

    public Alert analyzeActivity(String activity, String ipAddress) {
        String lowerActivity = activity.toLowerCase();
        
        String type = "Unknown";

        if (lowerActivity.contains("failed login") || lowerActivity.contains("brute force")) {
            type = "Brute Force";
        } else if (lowerActivity.contains("password") || lowerActivity.contains("urgent")) {
            type = "Phishing";
        } else if (lowerActivity.contains("unauthorized")) {
            type = "Unauthorized Access";
        } else {
            return new Alert("Safe", "LOW", "Activity looks safe", 0);
        }

        // Track occurrences based on IP, or by Activity Type if IP is unknown
        String trackingKey = ipAddress.equals("Unknown") ? type : ipAddress;
        
        int count = attemptCounts.getOrDefault(trackingKey, 0) + 1;
        attemptCounts.put(trackingKey, count);

        String severity;
        int riskScore;

        if (count < bruteForceThreshold) {
            severity = "LOW";
            riskScore = 30 + (count * 5); 
        } else if (count < bruteForceThreshold + 2) {
            severity = "MEDIUM";
            riskScore = 60 + ((count - bruteForceThreshold + 1) * 10);
        } else {
            severity = "HIGH";
            riskScore = 90 + ((count - bruteForceThreshold - 1) * 2);
            if (riskScore > 100) riskScore = 100; // Cap at 100
        }

        return new Alert(type, severity, type + " detected (Attempt " + count + ")", riskScore);
    }

    /**
     * Helper method to count occurrences of a substring in a string.
     */
    private int countOccurrences(String text, String match) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(match, index)) != -1) {
            count++;
            index += match.length();
        }
        return count;
    }

    // --- Simulation Methods ---

    public void simulateBruteForce() {
        String targetIp = "192.168.1." + (100 + random.nextInt(50));
        String activity = "Failed login, Failed login, Failed login attempt from " + targetIp;
        
        Alert alert = analyzeActivity(activity);
        db.insertLog(activity);
        db.insertAlert(alert.getType(), alert.getSeverity(), alert.getRiskScore(), alert.getTimestamp(), alert.getMessage());
    }

    public void simulatePhishing() {
        String activity = "Urgent: Reset your password now at http://malicious-link.com";
        
        Alert alert = analyzeActivity(activity);
        db.insertLog(activity);
        db.insertAlert(alert.getType(), alert.getSeverity(), alert.getRiskScore(), alert.getTimestamp(), alert.getMessage());
    }

    public void simulateUnauthorizedAccess() {
        String activity = "Unauthorized access attempt on secure backup volume.";
        
        Alert alert = analyzeActivity(activity);
        db.insertLog(activity);
        db.insertAlert(alert.getType(), alert.getSeverity(), alert.getRiskScore(), alert.getTimestamp(), alert.getMessage());
    }
}
