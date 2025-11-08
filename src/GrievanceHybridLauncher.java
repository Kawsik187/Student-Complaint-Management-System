import javax.swing.*;
import java.awt.*;

/**
 * Hybrid Launcher - Runs both Desktop App and Web Server
 * Students can choose: Desktop UI or Browser Access
 */
public class GrievanceHybridLauncher {
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            showLauncherDialog();
        });
    }
    
    private static void showLauncherDialog() {
        JDialog dialog = new JDialog();
        dialog.setTitle("Grievance Redressal System - Choose Mode");
        dialog.setModal(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout(20, 20));
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(null);
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(52, 152, 219));
        JLabel titleLabel = new JLabel("🎓 Grievance Redressal System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        headerPanel.add(titleLabel);
        
        // Content Panel
        JPanel contentPanel = new JPanel(new GridLayout(3, 1, 20, 20));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        contentPanel.setBackground(Color.WHITE);
        
        // Option 1: Desktop App
        JButton desktopBtn = createOptionButton(
            "💻 Desktop Application",
            "Full-featured desktop interface with advanced features",
            new Color(46, 204, 113)
        );
        desktopBtn.addActionListener(e -> {
            dialog.dispose();
            launchDesktopApp();
        });
        
        // Option 2: Web Server
        JButton webBtn = createOptionButton(
            "🌐 Web Server Mode",
            "Start web server - Access from browser (localhost:8080)",
            new Color(52, 152, 219)
        );
        webBtn.addActionListener(e -> {
            dialog.dispose();
            launchWebServer();
        });
        
        // Option 3: Both
        JButton bothBtn = createOptionButton(
            "🚀 Both (Desktop + Web)",
            "Run desktop app AND start web server simultaneously",
            new Color(155, 89, 182)
        );
        bothBtn.addActionListener(e -> {
            dialog.dispose();
            launchBoth();
        });
        
        contentPanel.add(desktopBtn);
        contentPanel.add(webBtn);
        contentPanel.add(bothBtn);
        
        // Footer
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(new Color(236, 240, 241));
        JLabel infoLabel = new JLabel("<html><center>Desktop: For administrator use with full features<br>" +
                "Web: Students can access from mobile/browser<br>" +
                "Both: Recommended for campus deployment</center></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(127, 140, 141));
        footerPanel.add(infoLabel);
        
        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(contentPanel, BorderLayout.CENTER);
        dialog.add(footerPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
    
    private static JButton createOptionButton(String title, String description, Color color) {
        JButton button = new JButton();
        button.setLayout(new BorderLayout());
        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 3, true),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(color);
        
        JLabel descLabel = new JLabel("<html>" + description + "</html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descLabel.setForeground(new Color(127, 140, 141));
        
        JPanel textPanel = new JPanel(new BorderLayout(0, 5));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(descLabel, BorderLayout.CENTER);
        
        button.add(textPanel, BorderLayout.CENTER);
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 20));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
            }
        });
        
        return button;
    }
    
    private static void launchDesktopApp() {
        new Thread(() -> {
            System.out.println("🖥️  Launching Desktop Application...");
            GrievanceRedressalApp.main(null);
        }).start();
    }
    
    private static void launchWebServer() {
        new Thread(() -> {
            System.out.println("🌐 Starting Web Server...");
            try {
                GrievanceWebServer.main(null);
                showWebServerInfo();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Error starting web server:\n" + e.getMessage(),
                    "Web Server Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }).start();
    }
    
    private static void launchBoth() {
        // Start web server in background
        new Thread(() -> {
            System.out.println("🌐 Starting Web Server...");
            try {
                GrievanceWebServer.main(null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        
        // Start desktop app
        new Thread(() -> {
            try {
                Thread.sleep(1000); // Wait for web server to initialize
                System.out.println("🖥️  Launching Desktop Application...");
                GrievanceRedressalApp.main(null);
                showBothInfo();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    private static void showWebServerInfo() {
        JOptionPane.showMessageDialog(null,
            "🌐 Web Server Started Successfully!\n\n" +
            "Access the portal from:\n" +
            "• Local: http://localhost:8080\n" +
            "• Network: http://[YOUR-IP]:8080\n\n" +
            "Students can now:\n" +
            "✓ Access from web browsers\n" +
            "✓ Use on mobile devices\n" +
            "✓ Submit complaints online\n\n" +
            "Keep this window open to keep the server running.",
            "Web Server Running",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private static void showBothInfo() {
        JOptionPane.showMessageDialog(null,
            "🚀 Hybrid Mode Active!\n\n" +
            "Desktop App: Running (for admin use)\n" +
            "Web Server: http://localhost:8080 (for students)\n\n" +
            "Admins: Use the desktop application\n" +
            "Students: Access via browser or mobile\n\n" +
            "Both modes share the same database!",
            "Hybrid Mode Running",
            JOptionPane.INFORMATION_MESSAGE);
    }
}
