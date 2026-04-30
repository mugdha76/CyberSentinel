package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Alert {
    private String type;
    private String severity;
    private String message;
    private int riskScore;
    private String timestamp;

    public Alert(String type, String severity, String message, int riskScore) {
        this.type = type;
        this.severity = severity;
        this.message = message;
        this.riskScore = riskScore;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        this.timestamp = LocalDateTime.now().format(formatter);
    }

    public String getType() {
        return type;
    }

    public String getSeverity() {
        return severity;
    }

    public String getMessage() {
        return message;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
