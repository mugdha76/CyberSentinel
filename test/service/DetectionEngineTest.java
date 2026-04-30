package service;

import database.DBConnection;
import model.Alert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DetectionEngineTest {
    private DBConnection db;
    private DetectionEngine engine;

    @BeforeEach
    public void setUp() {
        // In a real scenario, we would use a mock DB or H2 in-memory DB
        db = new DBConnection();
        engine = new DetectionEngine(db);
    }

    @Test
    public void testSimulationTriggers() {
        // Asserting that the engine is properly initialized
        assertNotNull(engine);
    }

    @Test
    public void testSeverityEscalation() {
        String ip = "192.168.1.50";
        String activity = "Failed login attempt from " + ip;

        // Attempt 1: LOW
        Alert alert1 = engine.analyzeActivity(activity);
        assertEquals("LOW", alert1.getSeverity(), "First attempt should be LOW");
        assertTrue(alert1.getRiskScore() < 60);

        // Attempt 2: LOW
        Alert alert2 = engine.analyzeActivity(activity);
        assertEquals("LOW", alert2.getSeverity(), "Second attempt should be LOW");

        // Attempt 3: MEDIUM
        Alert alert3 = engine.analyzeActivity(activity);
        assertEquals("MEDIUM", alert3.getSeverity(), "Third attempt should be MEDIUM");

        // Attempt 4: MEDIUM
        Alert alert4 = engine.analyzeActivity(activity);
        assertEquals("MEDIUM", alert4.getSeverity(), "Fourth attempt should be MEDIUM");

        // Attempt 5: HIGH
        Alert alert5 = engine.analyzeActivity(activity);
        assertEquals("HIGH", alert5.getSeverity(), "Fifth attempt should be HIGH");
        assertTrue(alert5.getRiskScore() >= 90);
    }
}
