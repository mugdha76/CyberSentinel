package gui;

import database.DBConnection;
import util.Constants;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * A highly polished, premium Login Frame for the CyberSentinel system.
 * Uses Graphics2D for custom rendering and modern UI effects.
 */
public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private DBConnection db;

    public LoginFrame(DBConnection db) {
        this.db = db;
        
        setTitle("CyberSentinel - Authentication");
        setSize(500, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setUndecorated(false); // Changed to false for better user experience but kept custom theme
        
        // Background with a subtle gradient
        JPanel bgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Constants.COLOR_BG, 
                                                 0, getHeight(), new Color(20, 20, 30));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bgPanel.setLayout(new GridBagLayout());
        
        // --- PREMIUM ROUNDED LOGIN CARD ---
        RoundedPanel card = new RoundedPanel(40, Constants.COLOR_CARD_BG);
        card.setPreferredSize(new Dimension(380, 500));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(50, 40, 50, 40));
        
        // 1. Branding
        JLabel titleLabel = new JLabel("CyberSentinel") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                // Subtle text shadowing for "glow"
                g2.setColor(Constants.COLOR_GLOW);
                g2.drawString(getText(), 2, 32);
                super.paintComponent(g);
            }
        };
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(Constants.COLOR_ACCENT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("THREAT SIMULATION & DETECTION SYSTEM");
        subtitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        subtitleLabel.setForeground(Constants.COLOR_TEXT_DIM);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // 2. Inputs
        usernameField = createStyledTextField("OPERATOR ID");
        passwordField = createStyledPasswordField();
        
        // 3. Premium Button
        StyledButton loginButton = new StyledButton("AUTH SYSTEM ENTRY");
        loginButton.addActionListener(this::handleLogin);
        
        // 4. Status Footer (Initialized later)
        
        // Assembly
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(subtitleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 60)));
        
        card.add(createLabel("USERNAME"));
        card.add(usernameField);
        card.add(Box.createRigidArea(new Dimension(0, 25)));
        
        card.add(createLabel("PASSWORD"));
        card.add(passwordField);
        card.add(Box.createRigidArea(new Dimension(0, 50)));
        
        card.add(loginButton);
        card.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Dynamic status label field initialization
        this.statusLabel = new JLabel();
        updateStatusLabel();
        this.statusLabel.setFont(new Font("Consolas", Font.BOLD, 9));
        this.statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(this.statusLabel);
        
        bgPanel.add(card);
        add(bgPanel);
    }
    
    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setBackground(new Color(30, 30, 47));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Constants.COLOR_ACCENT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 90), 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        field.setMaximumSize(new Dimension(320, 50));
        return field;
    }
    
    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setBackground(new Color(30, 30, 47));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Constants.COLOR_ACCENT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 90), 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        field.setMaximumSize(new Dimension(320, 50));
        return field;
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(new Color(120, 120, 160));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(0, 0, 5, 0));
        return label;
    }
    
    private void handleLogin(ActionEvent e) {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        // Check if database is connected
        if (!db.isConnected()) {
            // Requirement 4: Show user message popup
            JOptionPane.showMessageDialog(this, 
                "Database not connected. Running in Offline Mode.", 
                "Offline Mode", JOptionPane.INFORMATION_MESSAGE);
            
            // Requirement 2: Implement Offline Mode login (admin/admin123)
            if (username.equals("admin") && password.equals("admin123")) {
                JOptionPane.showMessageDialog(this, "Login Successful (Offline Mode)!");
                launchDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials for Offline Mode!");
            }
            return;
        }

        // Online mode validation
        if (db.validateUser(username, password)) {
            JOptionPane.showMessageDialog(this, "Login Successful!");
            launchDashboard();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Credentials!");
        }
    }

    private void launchDashboard() {
        try {
            DashboardFrame dashboard = new DashboardFrame(db);
            dashboard.setVisible(true);
            this.dispose();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DASHBOARD ERROR\nFailed to launch dashboard: " + ex.getMessage());
        }
    }

    private void updateStatusLabel() {
        if (db != null && db.isConnected()) {
            statusLabel.setText("● DATABASE: ONLINE");
            statusLabel.setForeground(new Color(0, 255, 127, 150));
        } else {
            statusLabel.setText("● DATABASE: OFFLINE");
            statusLabel.setForeground(new Color(255, 100, 100, 200));
        }
    }

    // --- CUSTOM PAINTED COMPONENTS ---

    class RoundedPanel extends JPanel {
        private int radius;
        private Color color;

        public RoundedPanel(int radius, Color color) {
            this.radius = radius;
            this.color = color;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), radius, radius));
            
            // Subtle highlighting border
            g2.setColor(new Color(255, 255, 255, 20));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(1, 1, getWidth()-2, getHeight()-2, radius, radius));
        }
    }

    class StyledButton extends JButton {
        private Color currentBg = Constants.COLOR_ACCENT;

        public StyledButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.CENTER_ALIGNMENT);
            setMaximumSize(new Dimension(320, 50));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { currentBg = Constants.COLOR_ACCENT_HOVER; repaint(); }
                public void mouseExited(MouseEvent e) { currentBg = Constants.COLOR_ACCENT; repaint(); }
                public void mousePressed(MouseEvent e) { currentBg = Constants.COLOR_BG; repaint(); }
                public void mouseReleased(MouseEvent e) { currentBg = Constants.COLOR_ACCENT_HOVER; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw rounded background
            g2.setColor(currentBg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 15, 15));
            
            super.paintComponent(g);
        }
    }
}
