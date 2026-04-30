package service;

import model.Alert;
import java.util.ArrayList;
import java.util.List;

public class AlertService {
    private List<Alert> alerts;

    public AlertService() {
        this.alerts = new ArrayList<>();
    }
    
    public void addAlert(Alert alert) {
        alerts.add(alert);
    }

    public List<Alert> getAlerts() {
        return alerts;
    }

    public int getAlertCount() {
        return alerts.size();
    }

    public void clearAlerts() {
        alerts.clear();
    }
}
