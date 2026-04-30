package gui;

import database.DBConnection;
import service.DetectionEngine;
import util.Constants;
import model.Alert;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Final Integrated Dashboard for CyberSentinel.
 * Connects GUI, Database, and Detection Logic end-to-end.
 */
public class DashboardFrame extends JFrame {
    private DBConnection db;
    private DetectionEngine engine;
    
    private DefaultTableModel logModel;
    private DefaultTableModel alertModel;
    private JLabel totalLogsLabel, totalAlertsLabel, highRiskAlertsLabel, threatLevelLabel;
    private JLabel lastAttackLabel, topThreatLabel;
    private Timer liveSimulationTimer;
    private java.util.Random random = new java.util.Random();
    private long lastPopupTime = 0;
    
    private java.util.Set<String> blockedIPs = new java.util.HashSet<>();
    private java.util.Map<String, Integer> ipAlertCount = new java.util.HashMap<>();
    private JTextArea blockedIPsArea;
    private JPanel timelineItemsPanel;

    public DashboardFrame(DBConnection db) {
        this.db = db;
        this.engine = new DetectionEngine(db);
        
        setTitle("CyberSentinel - Operational Control");
        setSize(1400, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Constants.COLOR_BG);
        setLayout(new BorderLayout());
        
        // Ensure logs.txt exists
        createSampleLogFileIfNotExists();
        
        // Modules
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setBackground(Constants.COLOR_BG);
        northPanel.add(createHeader(), BorderLayout.NORTH);
        
        JPanel statsContainer = new JPanel(new BorderLayout());
        statsContainer.setBackground(Constants.COLOR_BG);
        statsContainer.setBorder(new EmptyBorder(20, 20, 0, 20));
        statsContainer.add(createMetricsRow(), BorderLayout.CENTER);
        northPanel.add(statsContainer, BorderLayout.SOUTH);
        
        add(northPanel, BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Constants.COLOR_BG);
        centerPanel.setBorder(new EmptyBorder(10, 0, 20, 20));
        
        JPanel tablePanel = new JPanel(new GridLayout(2, 1, 20, 20));
        tablePanel.setBackground(Constants.COLOR_BG);
        tablePanel.add(createTableSection("SYSTEM ACTIVITY LOGS", logModel = new DefaultTableModel(new String[]{"Activity", "IP Address", "Timestamp"}, 0)));
        tablePanel.add(createTableSection("THREAT ALERTS (COLOR-CODED)", alertModel = new DefaultTableModel(new String[]{"Type", "Severity", "Risk Score", "Timestamp", "Message"}, 0)));
        
        centerPanel.add(tablePanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
        add(createTimelineSection(), BorderLayout.EAST);
        
        liveSimulationTimer = new Timer(3000, e -> {
            int attackType = random.nextInt(3);
            if (attackType == 0) {
                runIntegratedSimulation("Brute Force attempt: failed login, failed login from 192.168.1." + random.nextInt(255), false);
            } else if (attackType == 1) {
                runIntegratedSimulation("Urgent: Password reset required for administrator account", false);
            } else {
                runIntegratedSimulation("Unauthorized access attempt on /root/secrets.gpg", false);
            }
            int nextDelay = 3000 + random.nextInt(5001);
            liveSimulationTimer.setDelay(nextDelay);
        });
        
        refreshData();
    }
    
    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Constants.COLOR_SIDEBAR);
        panel.setPreferredSize(new Dimension(0, 60));
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(50, 50, 70)));
        
        JLabel title = new JLabel("  CYBERSENTINEL | SECURITY MONITORING");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(Constants.COLOR_ACCENT);
        panel.add(title, BorderLayout.WEST);
        
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        rightHeader.setOpaque(false);

        JLabel dbStatusLabel = new JLabel(db.isConnected() ? "DATABASE: ONLINE " : "DATABASE: OFFLINE ");
        dbStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        dbStatusLabel.setForeground(db.isConnected() ? new Color(0, 255, 127) : new Color(255, 100, 100));
        rightHeader.add(dbStatusLabel);

        threatLevelLabel = new JLabel("SYSTEM INTEGRITY: SCANNING... ");
        threatLevelLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        rightHeader.add(threatLevelLabel);
        
        panel.add(rightHeader, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createSidebar() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(280, 0));
        panel.setBackground(Constants.COLOR_SIDEBAR);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(30, 20, 30, 20));
        
        JButton autoPilotBtn = createSidebarButton("START LIVE SIMULATION", null);
        autoPilotBtn.setBackground(new Color(40, 120, 60)); // Dark green for Dark theme
        autoPilotBtn.setForeground(Color.WHITE);
        
        JLabel liveModeLabel = new JLabel(" ");
        liveModeLabel.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 11));
        liveModeLabel.setForeground(new Color(255, 100, 100)); // Red warning color
        liveModeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        liveModeLabel.setBorder(new EmptyBorder(5, 15, 0, 0));

        autoPilotBtn.addActionListener(e -> {
            if (liveSimulationTimer.isRunning()) {
                liveSimulationTimer.stop();
                autoPilotBtn.setText("START LIVE SIMULATION");
                autoPilotBtn.setBackground(new Color(40, 120, 60));
                liveModeLabel.setText(" ");
            } else {
                liveSimulationTimer.start();
                autoPilotBtn.setText("STOP LIVE SIMULATION");
                autoPilotBtn.setBackground(new Color(150, 40, 40));
                liveModeLabel.setText("Live Mode Active...");
            }
        });
        panel.add(autoPilotBtn);
        panel.add(liveModeLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        panel.add(createSidebarButton("SIMULATE BRUTE FORCE", e -> runIntegratedSimulation("Brute Force attempt: failed login, failed login from 192.168.1.55", true)));
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(createSidebarButton("SIMULATE PHISHING", e -> runIntegratedSimulation("Urgent: Password reset required for administrator account", true)));
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(createSidebarButton("SIMULATE ACCESS", e -> runIntegratedSimulation("Unauthorized access attempt on /root/secrets.gpg", true)));
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton randomBtn = createSidebarButton("TRIGGER RANDOM THREAT", e -> {
            String[] attacks = {
                "Brute Force attempt: failed login from 10.0.0." + (random.nextInt(254) + 1),
                "Suspicious Phishing link detected in email from 'support@bank.com'",
                "Unauthorized access attempt on restricted directory /etc/shadow",
                "Multiple failed API calls from unrecognized source 172.16.0.42",
                "Detected SQL Injection pattern in search query from 8.8.8.8"
            };
            runIntegratedSimulation(attacks[random.nextInt(attacks.length)], true);
        });
        randomBtn.setForeground(new Color(180, 150, 255));
        panel.add(randomBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton exportBtn = createSidebarButton("EXPORT LOGS", e -> exportLogsToCSV());
        exportBtn.setForeground(new Color(100, 200, 255));
        panel.add(exportBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        JButton loadFileBtn = createSidebarButton("LOAD LOGS FROM FILE", e -> processLogFile());
        loadFileBtn.setForeground(new Color(200, 200, 100)); // Yellow color
        panel.add(loadFileBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        JButton resetBtn = createSidebarButton("RESET SYSTEM", e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to reset all data? This action cannot be undone.", 
                "Confirm Reset", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                db.resetSystem();
                ipAlertCount.clear();
                blockedIPs.clear();
                updateBlockedIPsDisplay();
                refreshData();
            }
        });
        resetBtn.setForeground(new Color(255, 165, 0));
        panel.add(resetBtn);
        
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JLabel blockLabel = new JLabel(" BLOCKED IPs (Simulation)");
        blockLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        blockLabel.setForeground(new Color(255, 100, 100));
        panel.add(blockLabel);
        
        blockedIPsArea = new JTextArea("None");
        blockedIPsArea.setEditable(false);
        blockedIPsArea.setBackground(Constants.COLOR_SIDEBAR);
        blockedIPsArea.setForeground(new Color(255, 150, 150));
        blockedIPsArea.setFont(new Font("Consolas", Font.PLAIN, 11));
        blockedIPsArea.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        JScrollPane blockScroll = new JScrollPane(blockedIPsArea);
        blockScroll.setPreferredSize(new Dimension(240, 150));
        blockScroll.setMaximumSize(new Dimension(240, 150));
        blockScroll.setBorder(new LineBorder(new Color(60, 60, 80)));
        blockScroll.getViewport().setBackground(Constants.COLOR_SIDEBAR);
        panel.add(blockScroll);
        
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JLabel configLabel = new JLabel(" DETECTION SETTINGS");
        configLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        configLabel.setForeground(Constants.COLOR_ACCENT);
        panel.add(configLabel);
        
        JPanel configContainer = new JPanel();
        configContainer.setLayout(new BoxLayout(configContainer, BoxLayout.Y_AXIS));
        configContainer.setBackground(Constants.COLOR_SIDEBAR);
        configContainer.setBorder(new EmptyBorder(5, 5, 5, 5));

        JPanel thresholdRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        thresholdRow.setBackground(Constants.COLOR_SIDEBAR);
        JLabel tLabel = new JLabel("BF Threshold:  ");
        tLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tLabel.setForeground(Color.LIGHT_GRAY);
        
        JSpinner thresholdSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        thresholdSpinner.setPreferredSize(new Dimension(50, 25));
        thresholdSpinner.addChangeListener(e -> {
            engine.setBruteForceThreshold((int) thresholdSpinner.getValue());
        });
        
        thresholdRow.add(tLabel);
        thresholdRow.add(thresholdSpinner);
        configContainer.add(thresholdRow);
        panel.add(configContainer);
        
        panel.add(Box.createVerticalGlue());
        
        JButton logoutBtn = createSidebarButton("LOGOUT SESSION", e -> {
            dispose();
            new LoginFrame(db).setVisible(true);
        });
        logoutBtn.setForeground(new Color(255, 100, 100));
        panel.add(logoutBtn);
        
        return panel;
    }

    private void createSampleLogFileIfNotExists() {
        // logs.txt
        java.io.File txtFile = new java.io.File("logs.txt");
        if (!txtFile.exists()) {
            try (java.io.BufferedWriter writer = new java.io.BufferedWriter(new java.io.FileWriter(txtFile))) {
                writer.write("Failed login attempt from user admin\n");
                writer.write("Multiple failed login attempts detected\n");
                writer.write("Unauthorized access to secure file\n");
            } catch (java.io.IOException ex) {
                System.err.println("Could not create sample logs.txt: " + ex.getMessage());
            }
        }
        // logs.csv
        java.io.File csvFile = new java.io.File("logs.csv");
        if (!csvFile.exists()) {
            try (java.io.BufferedWriter writer = new java.io.BufferedWriter(new java.io.FileWriter(csvFile))) {
                writer.write("Activity,IP\n");
                writer.write("Brute force attack detected,192.168.1.10\n");
                writer.write("Unauthorized access to /root,10.0.0.5\n");
                writer.write("Suspicious phishing link click,172.16.0.1\n");
            } catch (java.io.IOException ex) {
                System.err.println("Could not create sample logs.csv: " + ex.getMessage());
            }
        }
    }

    private void processLogFile() {
        java.io.File csvFile = new java.io.File("logs.csv");
        java.io.File txtFile = new java.io.File("logs.txt");
        
        if (csvFile.exists()) {
            processFile(csvFile, true);
        } else if (txtFile.exists()) {
            processFile(txtFile, false);
        } else {
            JOptionPane.showMessageDialog(this, "Neither logs.csv nor logs.txt found!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void processFile(java.io.File file, boolean isCSV) {
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(file))) {
            String line;
            int count = 0;
            if (isCSV) reader.readLine(); // Skip CSV header
            
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                
                if (isCSV) {
                    String[] parts = line.split(",");
                    if (parts.length >= 2) {
                        runIntegratedSimulation(parts[0].trim(), parts[1].trim(), false);
                    } else {
                        runIntegratedSimulation(line.trim(), null, false);
                    }
                } else {
                    runIntegratedSimulation(line.trim(), null, false);
                }
                count++;
            }
            JOptionPane.showMessageDialog(this, "Successfully processed " + count + " logs from " + file.getName(), "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading " + file.getName() + ": " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportLogsToCSV() {
        List<String> logs = db.fetchLogs();
        try (java.io.BufferedWriter writer = new java.io.BufferedWriter(new java.io.FileWriter("logs.csv"))) {
            writer.write("Activity,IP Address,Timestamp\n");
            for (String log : logs) {
                // db.fetchLogs() returns "Activity | IP | Timestamp"
                // Replace " | " with "," for true CSV format
                String csvLine = log.replace(" | ", ",");
                writer.write(csvLine + "\n");
            }
            JOptionPane.showMessageDialog(this, "Logs exported successfully to logs.csv", "Export Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to export logs: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Extracts an IP address from a given string using regex.
     */
    private String extractIP(String activity) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\b(?:[0-9]{1,3}\\.){3}[0-9]{1,3}\\b");
        java.util.regex.Matcher matcher = pattern.matcher(activity);
        if (matcher.find()) {
            return matcher.group();
        }
        return "Unknown";
    }

    /**
     * CORE LOGIC INTEGRATION (End-to-End)
     */
    private void runIntegratedSimulation(String activity, boolean showPopup) {
        runIntegratedSimulation(activity, null, showPopup);
    }

    private void runIntegratedSimulation(String activity, String providedIP, boolean showPopup) {
        // 1. Generate activity string (Passed as argument)
        
        // 2. Extract IP and Insert into logs table
        String ipAddress = (providedIP != null) ? providedIP : extractIP(activity);
        db.insertLog(activity, ipAddress);
        
        // 3. Call DetectionEngine.analyzeActivity()
        Alert alert = engine.analyzeActivity(activity);
        
        // 4. If threat detected (anything other than Safe/LOW)
        if (!alert.getType().equals("Safe")) {
            // Insert alert into alerts table
            db.insertAlert(alert.getType(), alert.getSeverity(), alert.getRiskScore(), alert.getTimestamp(), alert.getMessage());
            
            // Check IP Blacklisting
            if (alert.getSeverity().equalsIgnoreCase("HIGH") || alert.getSeverity().equalsIgnoreCase("CRITICAL")) {
                if (!ipAddress.equals("Unknown")) {
                    int count = ipAlertCount.getOrDefault(ipAddress, 0) + 1;
                    ipAlertCount.put(ipAddress, count);
                    if (count >= 3 && !blockedIPs.contains(ipAddress)) {
                        blockedIPs.add(ipAddress);
                        updateBlockedIPsDisplay();
                    }
                }
            }
            
            // --- ENHANCED NOTIFICATION SYSTEM ---
            boolean isHighRisk = alert.getSeverity().equalsIgnoreCase("HIGH") || alert.getSeverity().equalsIgnoreCase("CRITICAL");
            long now = System.currentTimeMillis();
            
            if (isHighRisk && (now - lastPopupTime > 10000)) { // 10s anti-spam cooldown
                lastPopupTime = now;
                SwingUtilities.invokeLater(() -> {
                    JOptionPane pane = new JOptionPane(
                        "⚠ HIGH RISK DETECTED\n\n" +
                        "Type: " + alert.getType() + "\n" +
                        "Message: " + alert.getMessage(),
                        JOptionPane.ERROR_MESSAGE);
                    JDialog dialog = pane.createDialog(this, "Critical Security Alert");
                    dialog.setModal(false); // No UI freezing
                    dialog.setVisible(true);
                    
                    // Auto-close after 5 seconds for smooth UX
                    Timer autoClose = new Timer(5000, e -> dialog.dispose());
                    autoClose.setRepeats(false);
                    autoClose.start();
                });
            } else if (showPopup && !isHighRisk) {
                // Simple feedback for manual simulations that aren't high risk
                JOptionPane.showMessageDialog(this, 
                    "Threat Detected: " + alert.getType() + " (" + alert.getSeverity() + ")",
                    "Security Update", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        
        // 5. Refresh Tables and Metrics
        refreshData();
    }

    private void updateBlockedIPsDisplay() {
        if (blockedIPs.isEmpty()) {
            blockedIPsArea.setText("None");
        } else {
            blockedIPsArea.setText(String.join("\n", blockedIPs));
        }
    }


    private void refreshData() {
        // Requirement 3 & 5: Prevent crashes and keep features working without DB
        List<String> logs = db.fetchLogs();
        List<String> alerts = db.fetchAlerts();

        // If offline, lists will be empty but we can still show totals from current session if we had local tracking,
        // but for now we follow the requirement to just use what's available (which is empty lists from DBConnection).
        totalLogsLabel.setText(String.valueOf(logs.size()));
        totalAlertsLabel.setText(String.valueOf(alerts.size()));
        long highRiskCount = alerts.stream().filter(a -> a.contains("HIGH") || a.contains("CRITICAL")).count();
        highRiskAlertsLabel.setText(String.valueOf(highRiskCount));

        timelineItemsPanel.removeAll();
        int count = 0;
        for (String alertStr : alerts) {
            if (count >= 10) break;
            String[] parts = alertStr.split(" \\| ");
            if (parts.length >= 5) {
                timelineItemsPanel.add(createTimelineItem(parts[3], parts[0], parts[1], parts[4]));
                timelineItemsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            } else if (parts.length >= 4) {
                timelineItemsPanel.add(createTimelineItem(parts[3], parts[0], parts[1], "No detailed message available."));
                timelineItemsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            count++;
        }
        timelineItemsPanel.revalidate();
        timelineItemsPanel.repaint();

        // Analytics Logic
        String lastAttack = "None";
        String topThreat = "None";
        
        if (!alerts.isEmpty()) {
            String lastAlertRaw = alerts.get(0); // Since it's ordered by DESC
            lastAttack = lastAlertRaw.split(" \\| ")[0];
            
            java.util.Map<String, Long> counts = alerts.stream()
                .map(a -> a.split(" \\| ")[0])
                .collect(java.util.stream.Collectors.groupingBy(e -> e, java.util.stream.Collectors.counting()));
                
            topThreat = counts.entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse("None");
        }
        
        lastAttackLabel.setText(lastAttack);
        topThreatLabel.setText(topThreat);

        if (highRiskCount > 10) { threatLevelLabel.setText("STATUS: CRITICAL THREAT "); threatLevelLabel.setForeground(Color.RED); }
        else if (highRiskCount > 5) { threatLevelLabel.setText("STATUS: ELEVATED RISK "); threatLevelLabel.setForeground(Color.ORANGE); }
        else { threatLevelLabel.setText("STATUS: OPTIMAL "); threatLevelLabel.setForeground(Color.GREEN); }

        logModel.setRowCount(0);
        for (String log : logs) {
            String[] parts = log.split(" \\| ");
            if (parts.length >= 3) {
                logModel.addRow(new Object[]{parts[0], parts[1], parts[2]});
            } else {
                logModel.addRow(new Object[]{log, "Unknown", "N/A"});
            }
        }

        alertModel.setRowCount(0);
        for (String alert : alerts) {
            String[] parts = alert.split(" \\| ");
            if (parts.length >= 5) alertModel.addRow(new Object[]{parts[0], parts[1], parts[2], parts[3], parts[4]});
            else if (parts.length == 4) alertModel.addRow(new Object[]{parts[0], parts[1], parts[2], "N/A", parts[3]});
            else if (parts.length == 3) alertModel.addRow(new Object[]{parts[0], parts[1], "N/A", "N/A", parts[2]});
            else alertModel.addRow(new Object[]{alert, "N/A", "N/A", "N/A", "N/A"});
        }
    }

    private JPanel createMetricsRow() {
        JPanel row = new JPanel(new GridLayout(1, 5, 20, 0));
        row.setBackground(Constants.COLOR_BG);
        row.setBorder(new EmptyBorder(0, 0, 20, 0));
        row.add(createMetricCard("TOTAL LOGS", totalLogsLabel = new JLabel("0"), Constants.COLOR_ACCENT));
        row.add(createMetricCard("TOTAL ALERTS", totalAlertsLabel = new JLabel("0"), Color.ORANGE));
        row.add(createMetricCard("HIGH RISK ALERTS", highRiskAlertsLabel = new JLabel("0"), Color.RED));
        row.add(createMetricCard("LAST ATTACK", lastAttackLabel = new JLabel("None"), new Color(150, 150, 255)));
        row.add(createMetricCard("TOP THREAT", topThreatLabel = new JLabel("None"), new Color(255, 100, 150)));
        return row;
    }

    private JPanel createMetricCard(String title, JLabel value, Color color) {
        JPanel c = new JPanel();
        c.setBackground(Constants.COLOR_CARD_BG);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(new CompoundBorder(new LineBorder(new Color(60, 60, 80)), new EmptyBorder(15, 20, 15, 20)));
        JLabel t = new JLabel(title); t.setFont(new Font("Segoe UI", Font.BOLD, 10)); t.setForeground(Color.GRAY);
        value.setFont(new Font("Segoe UI", Font.BOLD, 16)); value.setForeground(color);
        c.add(t); c.add(value);
        return c;
    }

    private JPanel createTableSection(String title, DefaultTableModel model) {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(Constants.COLOR_BG);
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(new Color(150, 150, 180));
        label.setBorder(new EmptyBorder(0, 5, 5, 0));
        section.add(label, BorderLayout.NORTH);
        
        JTable table = new JTable(model);
        table.setBackground(Constants.COLOR_CARD_BG);
        table.setForeground(Color.WHITE);
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        
        // --- SEVERITY COLOR CODING ---
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Get severity from the 2nd column (index 1) for Alerts table
                if (table.getColumnCount() >= 3) {
                    String severity = table.getValueAt(row, 1).toString();
                    if (severity.equalsIgnoreCase("HIGH") || severity.equalsIgnoreCase("CRITICAL")) {
                        c.setBackground(isSelected ? new Color(100, 40, 40) : new Color(60, 20, 20));
                        c.setForeground(Color.WHITE);
                    } else if (severity.equalsIgnoreCase("MEDIUM")) {
                        c.setBackground(isSelected ? new Color(100, 100, 40) : new Color(60, 60, 20));
                        c.setForeground(Color.WHITE);
                    } else if (severity.equalsIgnoreCase("LOW")) {
                        c.setBackground(isSelected ? new Color(40, 100, 40) : new Color(20, 60, 20));
                        c.setForeground(Color.WHITE);
                    } else {
                        c.setBackground(isSelected ? table.getSelectionBackground() : Constants.COLOR_CARD_BG);
                        c.setForeground(isSelected ? table.getSelectionForeground() : Color.WHITE);
                    }
                } else {
                    c.setBackground(isSelected ? table.getSelectionBackground() : Constants.COLOR_CARD_BG);
                    c.setForeground(isSelected ? table.getSelectionForeground() : Color.WHITE);
                }
                
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(new Color(50, 50, 70)));
        scroll.getViewport().setBackground(Constants.COLOR_CARD_BG);
        scroll.setPreferredSize(new Dimension(800, 200));
        section.add(scroll, BorderLayout.CENTER);
        return section;
    }

    private JPanel createTimelineSection() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBackground(Constants.COLOR_BG);
        panel.setBorder(new EmptyBorder(10, 0, 20, 20));

        JLabel title = new JLabel("RECENT ACTIVITY");
        title.setFont(new Font("Segoe UI", Font.BOLD, 11));
        title.setForeground(new Color(150, 150, 180));
        title.setBorder(new EmptyBorder(0, 5, 10, 0));
        panel.add(title, BorderLayout.NORTH);

        timelineItemsPanel = new JPanel();
        timelineItemsPanel.setLayout(new BoxLayout(timelineItemsPanel, BoxLayout.Y_AXIS));
        timelineItemsPanel.setBackground(Constants.COLOR_CARD_BG);
        
        JScrollPane scroll = new JScrollPane(timelineItemsPanel);
        scroll.setBorder(new LineBorder(new Color(50, 50, 70)));
        scroll.getViewport().setBackground(Constants.COLOR_CARD_BG);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTimelineItem(String timestamp, String type, String severity, String message) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        item.setMaximumSize(new Dimension(280, 45));
        item.setBackground(Constants.COLOR_CARD_BG);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Color coding based on severity
        Color severityColor = Color.GRAY;
        if (severity.equalsIgnoreCase("CRITICAL") || severity.equalsIgnoreCase("HIGH")) severityColor = Color.RED;
        else if (severity.equalsIgnoreCase("MEDIUM")) severityColor = Color.ORANGE;
        else if (severity.equalsIgnoreCase("LOW")) severityColor = Color.GREEN;
        
        item.setBorder(new CompoundBorder(
            new LineBorder(new Color(60, 60, 80), 1),
            BorderFactory.createMatteBorder(0, 4, 0, 0, severityColor)
        ));
        
        JLabel timeLabel = new JLabel(timestamp);
        timeLabel.setFont(new Font("Consolas", Font.PLAIN, 9));
        timeLabel.setForeground(Constants.COLOR_ACCENT);
        
        JLabel typeLabel = new JLabel(type);
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        typeLabel.setForeground(Color.WHITE);
        
        item.add(timeLabel);
        JLabel arrow = new JLabel("→");
        arrow.setForeground(Color.DARK_GRAY);
        item.add(arrow);
        item.add(typeLabel);
        
        item.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                JOptionPane.showMessageDialog(DashboardFrame.this, 
                    "--- ACTIVITY DETAILS ---\n" +
                    "Time: " + timestamp + "\n" +
                    "Type: " + type + "\n" +
                    "Severity: " + severity + "\n\n" +
                    "Message: " + message,
                    "Timeline Event Details",
                    JOptionPane.INFORMATION_MESSAGE);
            }
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                item.setBackground(new Color(55, 55, 85));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                item.setBackground(Constants.COLOR_CARD_BG);
            }
        });
        
        return item;
    }

    private JButton createSidebarButton(String text, java.awt.event.ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(240, 40));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btn.setForeground(Constants.COLOR_TEXT);
        btn.setBackground(new Color(40, 40, 60));
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(new Color(60, 60, 80), 1));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMargin(new Insets(0, 15, 0, 0));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (listener != null) btn.addActionListener(listener);
        return btn;
    }
}
