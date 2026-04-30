package model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

public class AttackTest {

    @Test
    public void testBruteForceAttackInitialization() {
        BruteForceAttack attack = new BruteForceAttack("B001", "HIGH", 10, "192.168.1.1");
        
        assertEquals("B001", attack.getId());
        assertEquals("Brute Force", attack.getType());
        assertEquals("HIGH", attack.getSeverity());
        assertEquals(10, attack.getLoginAttempts());
        assertEquals("192.168.1.1", attack.getTargetIp());
        assertNotNull(attack.getTimestamp());
    }

    @Test
    public void testPhishingAttackInitialization() {
        PhishingAttack attack = new PhishingAttack("P001", "MEDIUM", "scam@test.com", "http://malicious.com");
        
        assertEquals("P001", attack.getId());
        assertEquals("Phishing", attack.getType());
        assertEquals("scam@test.com", attack.getSourceEmail());
        assertEquals("http://malicious.com", attack.getMaliciousUrl());
    }

    @Test
    public void testAlertInitialization() {
        Alert alert = new Alert("Unauthorized Access", "CRITICAL", "Unauthorized access detected", 85);
        
        assertEquals("Unauthorized Access", alert.getType());
        assertEquals("Unauthorized access detected", alert.getMessage());
        assertEquals(85, alert.getRiskScore());
        assertNotNull(alert.getTimestamp());
        assertTrue(alert.getTimestamp().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }
}
