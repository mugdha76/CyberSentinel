package model;

public class BruteForceAttack extends Attack {
    private int loginAttempts;
    private String targetIp;

    public BruteForceAttack(String id, String severity, int loginAttempts, String targetIp) {
        super(id, "Brute Force", severity);
        this.loginAttempts = loginAttempts;
        this.targetIp = targetIp;
    }

    public int getLoginAttempts() {
        return loginAttempts;
    }

    public String getTargetIp() {
        return targetIp;
    }
}
