package model;

public class UnauthorizedAccess extends Attack {
    private String resourceName;
    private String userId;

    public UnauthorizedAccess(String id, String severity, String resourceName, String userId) {
        super(id, "Unauthorized Access", severity);
        this.resourceName = resourceName;
        this.userId = userId;
    }

    public String getResourceName() {
        return resourceName;
    }

    public String getUserId() {
        return userId;
    }
}
