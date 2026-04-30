package model;

import java.time.LocalDateTime;

public abstract class Attack {
    protected String id;
    protected String type;
    protected LocalDateTime timestamp;
    protected String severity;

    public Attack(String id, String type, String severity) {
        this.id = id;
        this.type = type;
        this.severity = severity;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getSeverity() {
        return severity;
    }
}
