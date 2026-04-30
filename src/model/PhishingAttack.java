package model;

public class PhishingAttack extends Attack {
    private String sourceEmail;
    private String maliciousUrl;

    public PhishingAttack(String id, String severity, String sourceEmail, String maliciousUrl) {
        super(id, "Phishing", severity);
        this.sourceEmail = sourceEmail;
        this.maliciousUrl = maliciousUrl;
    }

    public String getSourceEmail() {
        return sourceEmail;
    }

    public String getMaliciousUrl() {
        return maliciousUrl;
    }
}
