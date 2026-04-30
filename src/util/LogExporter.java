package util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.List;

/**
 * LogExporter handles writing database data to external files.
 */
public class LogExporter {
    
    /**
     * Exports a list of strings (logs/alerts) to a text file.
     */
    public static void exportToFile(String filename, List<String> logs, List<String> alerts) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("=================================================");
            writer.println("SECURITY THREAT SIMULATION REPORT");
            writer.println("Generated: " + LocalDateTime.now());
            writer.println("=================================================");
            
            writer.println("\n[ACTIVITY LOGS]");
            if (logs.isEmpty()) {
                writer.println("No logs recorded.");
            } else {
                for (String log : logs) {
                    writer.println(log);
                }
            }
            
            writer.println("\n[SECURITY ALERTS]");
            if (alerts.isEmpty()) {
                writer.println("No alerts recorded.");
            } else {
                for (String alert : alerts) {
                    writer.println(alert);
                }
            }
            
            writer.println("\n--- END OF REPORT ---");
            System.out.println("Export successful: " + filename);
        } catch (IOException e) {
            System.err.println("Export failed: " + e.getMessage());
        }
    }
}
