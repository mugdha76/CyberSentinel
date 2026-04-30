package util;

public class Constants {
    public static final String APP_NAME = "Cybersecurity Threat Simulation Dashboard";
    public static final String DB_URL = "jdbc:mysql://localhost:3306/cyber_threat_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = "mugdhaaaS@123";
    
    // Severity Levels
    public static final String SEVERITY_LOW = "LOW";
    public static final String SEVERITY_MEDIUM = "MEDIUM";
    public static final String SEVERITY_HIGH = "HIGH";
    public static final String SEVERITY_CRITICAL = "CRITICAL";

    // Theme Colors
    public static final java.awt.Color COLOR_BG = new java.awt.Color(30, 30, 47); // #1e1e2f
    public static final java.awt.Color COLOR_CARD_BG = new java.awt.Color(43, 43, 67);
    public static final java.awt.Color COLOR_ACCENT = new java.awt.Color(114, 137, 218); // Modern Slate Blue
    public static final java.awt.Color COLOR_ACCENT_HOVER = new java.awt.Color(140, 158, 225);
    public static final java.awt.Color COLOR_GLOW = new java.awt.Color(114, 137, 218, 50);
    public static final java.awt.Color COLOR_TEXT = new java.awt.Color(255, 255, 255);
    public static final java.awt.Color COLOR_TEXT_DIM = new java.awt.Color(200, 200, 200);
    public static final java.awt.Color COLOR_CARD = new java.awt.Color(45, 45, 78);
    public static final java.awt.Color COLOR_SIDEBAR = new java.awt.Color(22, 22, 34);

    // Fonts
    public static final java.awt.Font FONT_TITLE = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 24);
    public static final java.awt.Font FONT_LABEL = new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14);
}
