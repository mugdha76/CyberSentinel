package database;

import util.Constants;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DBConnection handles all database interactions for the CyberThreatSimulator.
 * Uses JDBC connection to MySQL.
 */
public class DBConnection {
    private Connection connection;

    public DBConnection() {
        // Use credentials from Constants
    }

    /**
     * Establishes a connection to the MySQL database.
     */
    public void connect() {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(Constants.DB_URL, Constants.DB_USER, Constants.DB_PASSWORD);
            System.out.println("Database connected successfully.");
        } catch (Exception e) {
            // If connection fails, do NOT crash the application
            System.out.println("Database not connected. Running in offline mode.");
            connection = null; // Ensure connection is null on failure
        }
    }

    /**
     * Creates necessary tables (users, logs, alerts) if they do not exist.
     * Also inserts a default admin user.
     */
    public void createTablesIfNotExist() {
        if (connection == null) return;

        try (Statement statement = connection.createStatement()) {
            // Create Users Table
            statement.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE, " +
                    "password VARCHAR(50))");

            // Create Logs Table
            statement.execute("CREATE TABLE IF NOT EXISTS logs (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "activity VARCHAR(255), " +
                    "ip_address VARCHAR(50), " +
                    "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP)");

            // Create Alerts Table
            statement.execute("CREATE TABLE IF NOT EXISTS alerts (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "type VARCHAR(50), " +
                    "severity VARCHAR(20), " +
                    "risk_score INT DEFAULT 0, " +
                    "timestamp VARCHAR(50), " +
                    "message VARCHAR(255))");

            try {
                statement.execute("ALTER TABLE alerts ADD COLUMN risk_score INT DEFAULT 0");
            } catch (SQLException e) {
                // Column likely already exists
            }
            try {
                statement.execute("ALTER TABLE alerts ADD COLUMN timestamp VARCHAR(50)");
            } catch (SQLException e) {
                // Column likely already exists
            }
            try {
                statement.execute("ALTER TABLE logs ADD COLUMN ip_address VARCHAR(50)");
            } catch (SQLException e) {
                // Column likely already exists
            }

            // Insert default admin user if not exists
            String insertUser = "INSERT IGNORE INTO users (username, password) VALUES ('admin', 'admin123')";
            statement.execute(insertUser);

            System.out.println("Tables checked/created and default user initialized.");
        } catch (SQLException e) {
            System.err.println("Table creation failed: " + e.getMessage());
        }
    }

    /**
     * Inserts an activity log entry into the database.
     */
    public void insertLog(String activity, String ipAddress) {
        if (connection == null) {
            System.err.println("Cannot insert log: Database not connected.");
            return;
        }
        String sql = "INSERT INTO logs (activity, ip_address) VALUES (?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, activity);
            pstmt.setString(2, ipAddress != null ? ipAddress : "Unknown");
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error inserting log: " + e.getMessage());
        }
    }

    /**
     * Overloaded method for simpler log insertion without IP.
     */
    public void insertLog(String activity) {
        insertLog(activity, null);
    }

    /**
     * Inserts an alert entry into the database.
     */
    public void insertAlert(String type, String severity, int riskScore, String timestamp, String message) {
        if (connection == null) {
            System.err.println("Cannot insert alert: Database not connected.");
            return;
        }
        String sql = "INSERT INTO alerts (type, severity, risk_score, timestamp, message) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, type);
            pstmt.setString(2, severity);
            pstmt.setInt(3, riskScore);
            pstmt.setString(4, timestamp);
            pstmt.setString(5, message);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error inserting alert: " + e.getMessage());
        }
    }

    /**
     * Fetches all activity logs from the database.
     */
    public List<String> fetchLogs() {
        List<String> logs = new ArrayList<>();
        if (connection == null) {
            System.err.println("Cannot fetch logs: Database not connected.");
            return logs;
        }
        String sql = "SELECT * FROM logs ORDER BY timestamp DESC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String ip = rs.getString("ip_address");
                if (ip == null) ip = "Unknown";
                String entry = rs.getString("activity") + " | " + ip + " | " + rs.getTimestamp("timestamp");
                logs.add(entry);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching logs: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Fetches all alerts from the database.
     */
    public List<String> fetchAlerts() {
        List<String> alerts = new ArrayList<>();
        if (connection == null) {
            System.err.println("Cannot fetch alerts: Database not connected.");
            return alerts;
        }
        String sql = "SELECT * FROM alerts ORDER BY id DESC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String entry = rs.getString("type") + " | " + rs.getString("severity") + " | " + rs.getInt("risk_score") + " | " + rs.getString("timestamp") + " | " + rs.getString("message");
                alerts.add(entry);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching alerts: " + e.getMessage());
        }
        return alerts;
    }

    /**
     * Validates user credentials against the database.
     */
    public boolean validateUser(String username, String password) {
        if (connection == null) {
            System.err.println("Validation failed: Database not connected.");
            return false;
        }
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Validation error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Clears all logs and alerts to reset the system.
     */
    public void resetSystem() {
        if (connection == null) {
            System.err.println("Cannot reset system: Database not connected.");
            return;
        }
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("DELETE FROM logs");
            stmt.executeUpdate("DELETE FROM alerts");
        } catch (SQLException e) {
            System.err.println("Error resetting system: " + e.getMessage());
        }
    }

    /**
     * Closes the database connection.
     */
    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }

    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
