import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import javax.swing.SwingUtilities;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;

// Core Classes
class Student {
    private String studentId;
    private String name;
    private String email;
    private String department;
    private String contactNumber;
    private String passwordHash;

    public Student(String studentId, String name, String email, String department, String contactNumber,
            String passwordHash) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.department = department;
        this.contactNumber = contactNumber;
        this.passwordHash = passwordHash;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String toString() {
        return studentId + " - " + name + " (" + department + ")";
    }
}

class Complaint {
    private String complaintId;
    private String studentId;
    private String title;
    private String description;
    private String category;
    private String assignedDepartment;
    private String status;
    private LocalDateTime submissionDate;
    private LocalDateTime resolutionDate;
    private int priority;
    private String feedback;

    // Constructor for new complaints
    public Complaint(String complaintId, String studentId, String title, String description, String category) {
        this.complaintId = complaintId;
        this.studentId = studentId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.status = "SUBMITTED";
        this.submissionDate = LocalDateTime.now();
        this.priority = determinePriority(category);
        this.assignedDepartment = assignDepartment(category);
    }

    private int determinePriority(String category) {
        if (category.equalsIgnoreCase("HARASSMENT") || category.equalsIgnoreCase("SAFETY") ||
                category.equalsIgnoreCase("DISCRIMINATION"))
            return 1;
        if (category.equalsIgnoreCase("ACADEMIC") || category.equalsIgnoreCase("FACILITIES"))
            return 2;
        return 3;
    }

    private String assignDepartment(String category) {
        switch (category.toUpperCase()) {
            case "ACADEMIC":
                return "ACADEMIC_AFFAIRS";
            case "FACILITIES":
                return "MAINTENANCE";
            case "HARASSMENT":
            case "DISCRIMINATION":
                return "STUDENT_AFFAIRS";
            case "SAFETY":
                return "SECURITY";
            case "HOSTEL":
                return "HOSTEL_MANAGEMENT";
            case "LIBRARY":
                return "LIBRARY";
            case "TRANSPORT":
                return "TRANSPORT";
            default:
                return "GENERAL_ADMINISTRATION";
        }
    }

    public String getComplaintId() {
        return complaintId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getAssignedDepartment() {
        return assignedDepartment;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getSubmissionDate() {
        return submissionDate;
    }

    public LocalDateTime getResolutionDate() {
        return resolutionDate;
    }

    public int getPriority() {
        return priority;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setStatus(String status) {
        this.status = status;
        if (status.equals("RESOLVED")) {
            this.resolutionDate = LocalDateTime.now();
        }
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public void setSubmissionDate(LocalDateTime submissionDate) {
        this.submissionDate = submissionDate;
    }

    public void setResolutionDate(LocalDateTime resolutionDate) {
        this.resolutionDate = resolutionDate;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public void setAssignedDepartment(String assignedDepartment) {
        this.assignedDepartment = assignedDepartment;
    }

    public String getPriorityString() {
        return priority == 1 ? "HIGH" : priority == 2 ? "MEDIUM" : "LOW";
    }

    public Object[] toTableRow() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return new Object[] {
                complaintId,
                title,
                category,
                getPriorityString(),
                status,
                submissionDate.format(formatter),
                assignedDepartment.replace("_", " ")
        };
    }
}

class GrievanceException extends Exception {
    public GrievanceException(String message) {
        super(message);
    }
}

// System Backend with SQLite Database
class GrievanceRedressalSystem {
    private Map<String, Student> students;
    private Map<String, Complaint> complaints;
    private List<String> notifications;
    private static final String DB_URL = "jdbc:sqlite:grievance.db";
    private static final String ADMIN_PASSWORD_HASH = hashPassword("admin123");
    private int complaintCounter;
    private Connection conn;

    public GrievanceRedressalSystem() {
        students = new HashMap<>();
        complaints = new HashMap<>();
        notifications = new ArrayList<>();
        complaintCounter = 1;
        initializeDatabase();
        loadData();
    }

    private void initializeDatabase() {
        try {
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");

            // Create database connection
            conn = DriverManager.getConnection(DB_URL);
            // Improve concurrency when both desktop and web server access the same SQLite file
            try (Statement pragma = conn.createStatement()) {
                pragma.execute("PRAGMA journal_mode=WAL;");
                pragma.execute("PRAGMA synchronous=NORMAL;");
                pragma.execute("PRAGMA busy_timeout=5000;");
            } catch (SQLException e) {
                System.err.println("Warning: could not set PRAGMA: " + e.getMessage());
            }

            // Create tables if they don't exist
            Statement stmt = conn.createStatement();

            // Students table
            String createStudentsTable = "CREATE TABLE IF NOT EXISTS students (" +
                    "student_id TEXT PRIMARY KEY," +
                    "name TEXT NOT NULL," +
                    "email TEXT NOT NULL," +
                    "department TEXT NOT NULL," +
                    "contact_number TEXT NOT NULL," +
                    "password_hash TEXT NOT NULL)";
            stmt.execute(createStudentsTable);

            // Complaints table
            String createComplaintsTable = "CREATE TABLE IF NOT EXISTS complaints (" +
                    "complaint_id TEXT PRIMARY KEY," +
                    "student_id TEXT NOT NULL," +
                    "student_name TEXT," +
                    "student_department TEXT," +
                    "title TEXT NOT NULL," +
                    "description TEXT NOT NULL," +
                    "category TEXT NOT NULL," +
                    "assigned_department TEXT NOT NULL," +
                    "status TEXT NOT NULL," +
                    "submission_date TEXT NOT NULL," +
                    "resolution_date TEXT," +
                    "priority INTEGER NOT NULL," +
                    "feedback TEXT," +
                    "FOREIGN KEY(student_id) REFERENCES students(student_id))";
            stmt.execute(createComplaintsTable);

            // Add columns if they don't exist (for existing databases)
            try {
                stmt.execute("ALTER TABLE complaints ADD COLUMN student_name TEXT");
            } catch (SQLException e) {
                // Column already exists, ignore
            }
            try {
                stmt.execute("ALTER TABLE complaints ADD COLUMN student_department TEXT");
            } catch (SQLException e) {
                // Column already exists, ignore
            }

            // Notifications table
            String createNotificationsTable = "CREATE TABLE IF NOT EXISTS notifications (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "student_id TEXT NOT NULL," +
                    "message TEXT NOT NULL," +
                    "timestamp TEXT NOT NULL," +
                    "FOREIGN KEY(student_id) REFERENCES students(student_id))";
            stmt.execute(createNotificationsTable);

            stmt.close();

            System.out.println("✅ Database initialized successfully!");

        } catch (ClassNotFoundException e) {
            System.err.println("❌ SQLite JDBC driver not found: " + e.getMessage());
            System.err.println("Please ensure sqlite-jdbc jar is in the classpath");
        } catch (SQLException e) {
            System.err.println("❌ Database initialization error: " + e.getMessage());
        }
    }

    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private void loadData() {
        try {
            // Load students from database
            String selectStudents = "SELECT * FROM students";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(selectStudents);

            while (rs.next()) {
                Student student = new Student(
                        rs.getString("student_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("department"),
                        rs.getString("contact_number"),
                        rs.getString("password_hash"));
                students.put(student.getStudentId(), student);
            }
            rs.close();

            // Load complaints from database
            String selectComplaints = "SELECT * FROM complaints";
            rs = stmt.executeQuery(selectComplaints);

            while (rs.next()) {
                String complaintId = rs.getString("complaint_id");
                String studentId = rs.getString("student_id");
                String title = rs.getString("title");
                String description = rs.getString("description");
                String category = rs.getString("category");

                Complaint complaint = new Complaint(complaintId, studentId, title, description, category);

                // Set status
                complaint.setStatus(rs.getString("status"));

                // Set feedback if exists
                String feedback = rs.getString("feedback");
                if (feedback != null) {
                    complaint.setFeedback(feedback);
                }

                // Set submission date from database (don't use current time!)
                String submissionDateStr = rs.getString("submission_date");
                if (submissionDateStr != null) {
                    complaint.setSubmissionDate(
                            LocalDateTime.parse(submissionDateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                }

                // Set resolution date from database if exists
                String resolutionDateStr = rs.getString("resolution_date");
                if (resolutionDateStr != null && !resolutionDateStr.isEmpty()) {
                    complaint.setResolutionDate(
                            LocalDateTime.parse(resolutionDateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                }

                // Set priority from database
                complaint.setPriority(rs.getInt("priority"));

                // Set assigned department from database
                complaint.setAssignedDepartment(rs.getString("assigned_department"));

                complaints.put(complaintId, complaint);

                // Update complaint counter
                int num = Integer.parseInt(complaintId.substring(1));
                complaintCounter = Math.max(complaintCounter, num + 1);
            }
            rs.close();

            // Load notifications from database
            String selectNotifications = "SELECT * FROM notifications ORDER BY timestamp DESC";
            rs = stmt.executeQuery(selectNotifications);

            while (rs.next()) {
                String notification = "[" + rs.getString("timestamp") + "] " +
                        rs.getString("student_id") + ": " +
                        rs.getString("message");
                notifications.add(notification);
            }
            rs.close();
            stmt.close();

            System.out.println("✅ Loaded " + students.size() + " students, " +
                    complaints.size() + " complaints from database");

        } catch (SQLException e) {
            System.err.println("❌ Error loading data: " + e.getMessage());
        }
    }

    public void registerStudent(String studentId, String name, String email, String department,
            String contactNumber, String password) throws GrievanceException {
        if (students.containsKey(studentId)) {
            throw new GrievanceException("Student with ID " + studentId + " already exists.");
        }

        String passwordHash = hashPassword(password);
        Student student = new Student(studentId, name, email, department, contactNumber, passwordHash);

        try {
            // Insert into database
            String insertSQL = "INSERT INTO students (student_id, name, email, department, contact_number, password_hash) "
                    +
                    "VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(insertSQL);
            pstmt.setString(1, studentId);
            pstmt.setString(2, name);
            pstmt.setString(3, email);
            pstmt.setString(4, department);
            pstmt.setString(5, contactNumber);
            pstmt.setString(6, passwordHash);
            pstmt.executeUpdate();
            pstmt.close();

            students.put(studentId, student);
            System.out.println("✅ Student registered: " + studentId);

        } catch (SQLException e) {
            throw new GrievanceException("Error saving student data: " + e.getMessage());
        }
    }

    public boolean authenticateStudent(String studentId, String password) {
        Student student = students.get(studentId);
        if (student == null)
            return false;
        return student.getPasswordHash().equals(hashPassword(password));
    }

    public boolean authenticateAdmin(String password) {
        return ADMIN_PASSWORD_HASH.equals(hashPassword(password));
    }

    public String submitComplaint(String studentId, String title, String description, String category)
            throws GrievanceException {
        if (!students.containsKey(studentId)) {
            throw new GrievanceException("Student not found. Please register first.");
        }

        Student student = students.get(studentId);
        String complaintId = "C" + String.format("%03d", complaintCounter++);
        Complaint complaint = new Complaint(complaintId, studentId, title, description, category);

        try {
            // Insert into database with student name and department
            String insertSQL = "INSERT INTO complaints (complaint_id, student_id, student_name, student_department, " +
                    "title, description, category, assigned_department, status, submission_date, priority) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(insertSQL);
            pstmt.setString(1, complaintId);
            pstmt.setString(2, studentId);
            pstmt.setString(3, student.getName());
            pstmt.setString(4, student.getDepartment());
            pstmt.setString(5, title);
            pstmt.setString(6, description);
            pstmt.setString(7, category);
            pstmt.setString(8, complaint.getAssignedDepartment());
            pstmt.setString(9, complaint.getStatus());
            pstmt.setString(10, complaint.getSubmissionDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            pstmt.setInt(11, complaint.getPriority());
            pstmt.executeUpdate();
            pstmt.close();

            complaints.put(complaintId, complaint);
            sendNotification(studentId, "Your complaint " + complaintId + " has been submitted successfully.");

            System.out.println("✅ Complaint submitted: " + complaintId);
            return complaintId;

        } catch (SQLException e) {
            throw new GrievanceException("Error saving complaint: " + e.getMessage());
        }
    }

    public Complaint getComplaint(String complaintId) {
        return complaints.get(complaintId);
    }

    public List<Complaint> getAllComplaints() {
        return new ArrayList<>(complaints.values());
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    public List<Complaint> getComplaintsByStudent(String studentId) {
        List<Complaint> result = new ArrayList<>();
        for (Complaint c : complaints.values()) {
            if (c.getStudentId().equals(studentId)) {
                result.add(c);
            }
        }
        return result;
    }

    public void updateStatus(String complaintId, String status, String feedback) {
        Complaint complaint = complaints.get(complaintId);
        if (complaint != null) {
            complaint.setStatus(status);
            if (feedback != null && !feedback.trim().isEmpty()) {
                complaint.setFeedback(feedback);
            }

            try {
                // Update in database
                String updateSQL = "UPDATE complaints SET status = ?, feedback = ?, resolution_date = ? WHERE complaint_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(updateSQL);
                pstmt.setString(1, status);
                pstmt.setString(2, feedback);

                if (status.equals("RESOLVED") && complaint.getResolutionDate() != null) {
                    pstmt.setString(3, complaint.getResolutionDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                } else {
                    pstmt.setString(3, null);
                }

                pstmt.setString(4, complaintId);
                pstmt.executeUpdate();
                pstmt.close();

                sendNotification(complaint.getStudentId(),
                        "Status update for complaint " + complaintId + ": " + status);
                System.out.println("✅ Complaint updated: " + complaintId);

            } catch (SQLException e) {
                System.err.println("❌ Error updating complaint: " + e.getMessage());
            }
        }
    }

    private void sendNotification(String studentId, String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String notification = "[" + timestamp + "] " + studentId + ": " + message;
        notifications.add(notification);

        try {
            // Insert into database
            String insertSQL = "INSERT INTO notifications (student_id, message, timestamp) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(insertSQL);
            pstmt.setString(1, studentId);
            pstmt.setString(2, message);
            pstmt.setString(3, timestamp);
            pstmt.executeUpdate();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error saving notification: " + e.getMessage());
        }
    }

    public List<String> getNotifications(String studentId) {
        List<String> result = new ArrayList<>();
        for (String n : notifications) {
            if (n.contains(studentId)) {
                result.add(n);
            }
        }
        return result;
    }

    public Map<String, Long> getStatusStats() {
        Map<String, Long> stats = new HashMap<>();
        for (Complaint c : complaints.values()) {
            Long count = stats.get(c.getStatus());
            stats.put(c.getStatus(), count == null ? 1 : count + 1);
        }
        return stats;
    }

    public boolean studentExists(String studentId) {
        return students.containsKey(studentId);
    }

    public Student getStudent(String studentId) {
        return students.get(studentId);
    }

    public void deleteComplaint(String complaintId) throws GrievanceException {
        Complaint complaint = complaints.get(complaintId);
        if (complaint == null) {
            throw new GrievanceException("Complaint not found.");
        }

        try {
            // Delete from database
            String deleteSQL = "DELETE FROM complaints WHERE complaint_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(deleteSQL);
            pstmt.setString(1, complaintId);
            int rows = pstmt.executeUpdate();
            pstmt.close();

            if (rows > 0) {
                // Remove from memory
                complaints.remove(complaintId);

                sendNotification(complaint.getStudentId(), "Your complaint " + complaintId + " has been deleted.");
                System.out.println("✅ Complaint deleted: " + complaintId);
            } else {
                throw new GrievanceException("Complaint not found in database.");
            }

        } catch (SQLException e) {
            throw new GrievanceException("Error deleting complaint: " + e.getMessage());
        }
    }

    public void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("✅ Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error closing database: " + e.getMessage());
        }
    }
}

// Main GUI Application
public class GrievanceRedressalApp extends JFrame {
    private GrievanceRedressalSystem system;
    // Admin client server URL (change to your public URL/IP when exposing server to internet)
    private static final String SERVER_URL = "http://localhost:8080";
    // Must match the token configured in the web server (ADMIN_API_TOKEN)
    private static final String ADMIN_API_TOKEN = "local-admin-secret-please-change";
    private final HttpClient httpClient = HttpClient.newBuilder().build();
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private String currentStudentId = null;
    private JLabel profileLabel;
    private DefaultTableModel complaintsTableModel;
    private JTable complaintsTable;

    // Enhanced Color Palette
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219); // Bright Blue
    private static final Color PRIMARY_DARK = new Color(41, 128, 185); // Darker Blue
    private static final Color PRIMARY_LIGHT = new Color(133, 193, 233); // Light Blue

    private static final Color SUCCESS_COLOR = new Color(46, 204, 113); // Emerald Green
    private static final Color SUCCESS_DARK = new Color(39, 174, 96); // Darker Green
    private static final Color SUCCESS_LIGHT = new Color(125, 206, 160); // Light Green

    private static final Color DANGER_COLOR = new Color(231, 76, 60); // Red

    private static final Color WARNING_COLOR = new Color(241, 196, 15); // Yellow
    private static final Color WARNING_DARK = new Color(243, 156, 18); // Orange
    private static final Color WARNING_LIGHT = new Color(247, 220, 111); // Light Yellow

    private static final Color INFO_COLOR = new Color(155, 89, 182); // Purple
    private static final Color INFO_DARK = new Color(142, 68, 173); // Dark Purple

    private static final Color ACCENT_COLOR = new Color(26, 188, 156); // Turquoise

    private static final Color DARK_TEXT = new Color(44, 62, 80); // Dark Blue-Gray

    private static final Color BG_COLOR = new Color(236, 240, 241); // Light Gray Background
    private static final Color HEADER_BG = new Color(52, 73, 94); // Dark Blue-Gray

    public GrievanceRedressalApp() {
        system = new GrievanceRedressalSystem();
        initializeSampleData();
        setupUI();

        // Add shutdown hook to close database connection
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                system.closeConnection();
            }
        });
    }

    private void initializeSampleData() {
        try {
            if (!system.studentExists("S001")) {
                system.registerStudent("S001", "Alice Johnson", "alice@university.edu", "Computer Science",
                        "9876543210", "pass123");
                system.registerStudent("S002", "Bob Smith", "bob@university.edu", "Electrical Engineering",
                        "9876543211", "pass123");
                system.registerStudent("S003", "Carol Brown", "carol@university.edu", "Mechanical Engineering",
                        "9876543212", "pass123");
            }
        } catch (GrievanceException e) {
            e.printStackTrace();
        }
    }

    private void setupUI() {
    setTitle("Complaint Management System for Students");

        // Set application icon with enhanced design
        try {
            BufferedImage icon = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = icon.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Draw circular gradient background
            GradientPaint gp = new GradientPaint(0, 0, new Color(52, 152, 219), 128, 128, new Color(155, 89, 182));
            g2d.setPaint(gp);
            g2d.fillOval(8, 8, 112, 112);

            // Add outer ring for depth
            g2d.setColor(new Color(255, 255, 255, 100));
            g2d.setStroke(new BasicStroke(4));
            g2d.drawOval(8, 8, 112, 112);

            // Draw shield shape for "protection/grievance resolution"
            g2d.setColor(Color.WHITE);
            int[] xPoints = { 64, 44, 44, 64, 84, 84 };
            int[] yPoints = { 30, 40, 80, 95, 80, 40 };
            g2d.fillPolygon(xPoints, yPoints, 6);

            // Draw checkmark inside shield
            g2d.setColor(new Color(46, 204, 113));
            g2d.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine(52, 60, 60, 70);
            g2d.drawLine(60, 70, 76, 50);

            g2d.dispose();
            setIconImage(icon);
        } catch (Exception e) {
            System.err.println("Could not set icon: " + e.getMessage());
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createDashboardPanel(), "DASHBOARD");
        mainPanel.add(createSubmitComplaintPanel(), "SUBMIT");
        mainPanel.add(createViewComplaintsPanel(), "VIEW");
        mainPanel.add(createAdminPanel(), "ADMIN");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
    }

    private JPanel createLoginPanel() {
        // Create gradient background panel
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY_COLOR, w, h, ACCENT_COLOR);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JPanel loginBox = new JPanel(new GridBagLayout());
        loginBox.setBackground(Color.WHITE);
        loginBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PRIMARY_LIGHT, 3, true),
                new EmptyBorder(40, 40, 40, 40)));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        // Add large logo icon at the top
        JLabel logoLabel = new JLabel("🛡️");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        loginBox.add(logoLabel, gbc);

        gbc.gridy++;
    JLabel titleLabel = new JLabel("Complaint Management System for Students");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
    titleLabel.setForeground(PRIMARY_COLOR);
    loginBox.add(titleLabel, gbc);

        gbc.gridy++;
    JLabel subtitleLabel = new JLabel("Ramapuram, Chennai - Complaint Management System");
    subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
    subtitleLabel.setForeground(DARK_TEXT);
    loginBox.add(subtitleLabel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel idLabel = new JLabel("User ID:");
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        idLabel.setForeground(DARK_TEXT);
        loginBox.add(idLabel, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        JTextField studentIdField = new JTextField(20);
        studentIdField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        studentIdField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PRIMARY_LIGHT, 2),
                new EmptyBorder(5, 10, 5, 10)));
        loginBox.add(studentIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passLabel.setForeground(DARK_TEXT);
        loginBox.add(passLabel, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        JPasswordField passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PRIMARY_LIGHT, 2),
                new EmptyBorder(5, 10, 5, 10)));
        loginBox.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton loginBtn = createStyledButton("Login", PRIMARY_COLOR);
        loginBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String studentId = studentIdField.getText().trim();
                String password = new String(passwordField.getPassword());

                if (studentId.isEmpty() || password.isEmpty()) {
                    showError("Please enter Student ID and Password");
                    return;
                }

                if (studentId.equals("ADMIN")) {
                    if (system.authenticateAdmin(password)) {
                        setTitle("Complaint Management System - Admin Panel");
                        updateAdminIcon();
                        cardLayout.show(mainPanel, "ADMIN");
                    } else {
                        showError("Invalid admin password!");
                    }
                } else if (system.studentExists(studentId)) {
                    if (system.authenticateStudent(studentId, password)) {
                        currentStudentId = studentId;
                        updateProfileDisplay();
                        cardLayout.show(mainPanel, "DASHBOARD");
                    } else {
                        showError("Invalid password!");
                    }
                } else {
                    showError("Student ID not found. Please register first.");
                }
                passwordField.setText("");
            }
        });
        loginBox.add(loginBtn, gbc);

        gbc.gridy++;
        JButton registerBtn = createStyledButton("Register New Student", SUCCESS_COLOR);
        registerBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showRegisterDialog();
            }
        });
        loginBox.add(registerBtn, gbc);

        centerPanel.add(loginBox);
        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    private void updateProfileDisplay() {
        if (currentStudentId != null && profileLabel != null) {
            Student student = system.getStudent(currentStudentId);
            if (student != null) {
                profileLabel.setText("👤 " + student.getName() + " (" + currentStudentId + ")");
            }
        }
    }

    private void updateAdminIcon() {
        try {
            BufferedImage icon = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = icon.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Create gradient background for admin icon
            GradientPaint gradient = new GradientPaint(0, 0, new Color(231, 76, 60),
                    128, 128, new Color(192, 57, 43));
            g2d.setPaint(gradient);
            g2d.fillRoundRect(10, 10, 108, 108, 25, 25);

            // Draw admin shield with lock
            g2d.setColor(Color.WHITE);
            int[] xPoints = { 64, 44, 44, 64, 84, 84 };
            int[] yPoints = { 35, 45, 75, 90, 75, 45 };
            g2d.fillPolygon(xPoints, yPoints, 6);

            // Draw lock icon inside shield
            g2d.setColor(new Color(52, 73, 94));
            // Lock body
            g2d.fillRoundRect(54, 60, 20, 18, 4, 4);
            // Lock shackle
            g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawArc(58, 52, 12, 12, 0, 180);
            // Keyhole
            g2d.setColor(new Color(231, 76, 60));
            g2d.fillOval(62, 65, 4, 4);
            g2d.fillRect(62, 68, 4, 5);

            g2d.dispose();
            setIconImage(icon);
        } catch (Exception e) {
            System.err.println("Could not update admin icon: " + e.getMessage());
        }
    }

    private void restoreDefaultIcon() {
        try {
            BufferedImage icon = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = icon.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Create gradient background
            GradientPaint gradient = new GradientPaint(0, 0, new Color(52, 152, 219),
                    128, 128, new Color(41, 128, 185));
            g2d.setPaint(gradient);
            g2d.fillRoundRect(10, 10, 108, 108, 25, 25);

            // Draw shield shape for "protection/grievance resolution"
            g2d.setColor(Color.WHITE);
            int[] xPoints = { 64, 44, 44, 64, 84, 84 };
            int[] yPoints = { 30, 40, 80, 95, 80, 40 };
            g2d.fillPolygon(xPoints, yPoints, 6);

            // Draw checkmark inside shield
            g2d.setColor(new Color(46, 204, 113));
            g2d.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine(52, 60, 60, 70);
            g2d.drawLine(60, 70, 76, 50);

            g2d.dispose();
            setIconImage(icon);
        } catch (Exception e) {
            System.err.println("Could not restore default icon: " + e.getMessage());
        }
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Enhanced header with gradient
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, HEADER_BG, w, 0, PRIMARY_COLOR);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel leftHeaderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftHeaderPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("📋 Student Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        leftHeaderPanel.add(titleLabel);

        profileLabel = new JLabel();
        profileLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        profileLabel.setForeground(SUCCESS_LIGHT);
        leftHeaderPanel.add(profileLabel);

        headerPanel.add(leftHeaderPanel, BorderLayout.WEST);

        JButton logoutBtn = createStyledButton("Logout", DANGER_COLOR);
        logoutBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                currentStudentId = null;
                profileLabel.setText("");
                cardLayout.show(mainPanel, "LOGIN");
            }
        });
        headerPanel.add(logoutBtn, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        buttonPanel.setBackground(BG_COLOR);

        JButton submitBtn = createDashboardButton("✍ Submit New Complaint", "File a new grievance", SUCCESS_COLOR,
                SUCCESS_DARK);
        submitBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "SUBMIT");
            }
        });

        JButton viewBtn = createDashboardButton("� View My Complaints", "Track your submitted complaints",
                PRIMARY_COLOR, PRIMARY_DARK);
        viewBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                refreshComplaintsTable();
                cardLayout.show(mainPanel, "VIEW");
            }
        });

        JButton notifBtn = createDashboardButton("🔔 Notifications", "View updates and notifications", WARNING_COLOR,
                WARNING_DARK);
        notifBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showNotifications();
            }
        });

        JButton helpBtn = createDashboardButton("💡 Help & Support", "Get help with the system", INFO_COLOR, INFO_DARK);
        helpBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showHelp();
            }
        });

        buttonPanel.add(submitBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(notifBtn);
        buttonPanel.add(helpBtn);

        panel.add(buttonPanel, BorderLayout.CENTER);

        return panel;
    }

    private JButton createDashboardButton(String title, String subtitle, Color color, Color darkColor) {
        JButton btn = new JButton("<html><div style='text-align: center;'><b style='font-size: 22px;'>"
                + title + "</b><br><br><span style='font-size: 14px; opacity: 0.9;'>" + subtitle
                + "</span></div></html>") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                int w = getWidth(), h = getHeight();

                // Add subtle shadow effect
                g2d.setColor(new Color(0, 0, 0, 30));
                g2d.fillRoundRect(3, 3, w - 3, h - 3, 25, 25);

                // Draw gradient background
                GradientPaint gp = new GradientPaint(0, 0, color, w, h, darkColor);
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, w - 3, h - 3, 25, 25);

                // Add subtle inner glow for depth
                g2d.setColor(new Color(255, 255, 255, 20));
                g2d.fillRoundRect(5, 5, w - 13, h / 3, 20, 20);

                super.paintComponent(g);
            }
        };
        btn.setContentAreaFilled(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(280, 140));
        btn.setBorder(new EmptyBorder(15, 15, 15, 15));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBorder(new CompoundBorder(
                        new LineBorder(new Color(255, 255, 255, 150), 3, true),
                        new EmptyBorder(12, 12, 12, 12)));
                btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
            }

            public void mouseExited(MouseEvent e) {
                btn.setBorder(new EmptyBorder(15, 15, 15, 15));
                btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
            }
        });

        return btn;
    }

    private JPanel createSubmitComplaintPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Enhanced header
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, SUCCESS_COLOR, w, 0, ACCENT_COLOR);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("📝 Submit New Complaint");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton backBtn = createStyledButton("← Back", HEADER_BG);
        backBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "DASHBOARD");
            }
        });
        headerPanel.add(backBtn, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PRIMARY_LIGHT, 2, true),
                new EmptyBorder(30, 30, 30, 30)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        final JTextField titleField = new JTextField(30);
        titleField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PRIMARY_LIGHT, 2),
                new EmptyBorder(8, 10, 8, 10)));

        final JTextArea descArea = new JTextArea(5, 30);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(new LineBorder(PRIMARY_LIGHT, 2));

        String[] categories = { "ACADEMIC", "INFRASTRUCTURE", "HOSTEL", "LIBRARY", "TRANSPORT", 
                "CANTEEN", "SPORTS", "ADMINISTRATIVE", "FINANCIAL", "HARASSMENT", "DISCRIMINATION", 
                "SAFETY", "OTHER" };
        final JComboBox<String> categoryCombo = new JComboBox<>(categories);
        categoryCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        categoryCombo.setBackground(Color.WHITE);
        categoryCombo.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PRIMARY_LIGHT, 2),
                new EmptyBorder(5, 5, 5, 5)));

        // Priority indicator label
        final JLabel priorityIndicator = new JLabel();
        priorityIndicator.setFont(new Font("Segoe UI", Font.BOLD, 13));
        updatePriorityIndicator(priorityIndicator, (String) categoryCombo.getSelectedItem());

        // Update priority indicator when category changes
        categoryCombo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updatePriorityIndicator(priorityIndicator, (String) categoryCombo.getSelectedItem());
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel titleLbl = new JLabel("📋 Complaint Title:");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setForeground(DARK_TEXT);
        formPanel.add(titleLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        JLabel catLbl = new JLabel("📂 Category:");
        catLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        catLbl.setForeground(DARK_TEXT);
        formPanel.add(catLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(categoryCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        JLabel priorityLbl = new JLabel("⚡ Auto Priority:");
        priorityLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        priorityLbl.setForeground(DARK_TEXT);
        formPanel.add(priorityLbl, gbc);
        gbc.gridx = 1;
        formPanel.add(priorityIndicator, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.anchor = GridBagConstraints.NORTH;
        JLabel descLbl = new JLabel("📝 Description:");
        descLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        descLbl.setForeground(DARK_TEXT);
        formPanel.add(descLbl, gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(descScroll, gbc);

        gbc.gridx = 1;
        gbc.gridy++;
        JButton submitBtn = createStyledButton("Submit Complaint", SUCCESS_COLOR);
        submitBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String title = titleField.getText().trim();
                String desc = descArea.getText().trim();

                if (!validateComplaint(title, desc)) {
                    return;
                }

                try {
                    String complaintId = system.submitComplaint(
                            currentStudentId,
                            title,
                            desc,
                            (String) categoryCombo.getSelectedItem());
                    showSuccess("Complaint submitted successfully!\nComplaint ID: " + complaintId);
                    titleField.setText("");
                    descArea.setText("");
                    categoryCombo.setSelectedIndex(0);
                } catch (GrievanceException ex) {
                    showError(ex.getMessage());
                }
            }
        });
        formPanel.add(submitBtn, gbc);

        panel.add(formPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createViewComplaintsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Enhanced header with gradient
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY_COLOR, w, 0, INFO_COLOR);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("👁️ My Complaints");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton backBtn = createStyledButton("← Back", HEADER_BG);
        backBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "DASHBOARD");
            }
        });
        headerPanel.add(backBtn, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        String[] columns = { "ID", "Title", "Category", "Priority", "Status", "Submitted", "Department" };
        complaintsTableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        complaintsTable = new JTable(complaintsTableModel);
        complaintsTable.setRowHeight(28);
        complaintsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        complaintsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        complaintsTable.setSelectionBackground(PRIMARY_LIGHT);
        complaintsTable.setSelectionForeground(DARK_TEXT);
        complaintsTable.setGridColor(new Color(200, 200, 200));

        // Custom header renderer with bold black text
        complaintsTable.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value.toString());
                label.setFont(new Font("Segoe UI", Font.BOLD, 16));
                label.setForeground(Color.BLACK);
                label.setBackground(new Color(240, 240, 240));
                label.setOpaque(true);
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 1, 2, 1, Color.GRAY),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)));
                label.setHorizontalAlignment(JLabel.CENTER);
                return label;
            }
        });
        complaintsTable.getTableHeader().setPreferredSize(new Dimension(0, 40));
        complaintsTable.getTableHeader().setReorderingAllowed(false);

        // Add double-click listener to view details
        complaintsTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showComplaintDetails();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(complaintsTable);
        scrollPane.setBorder(new LineBorder(PRIMARY_COLOR, 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(BG_COLOR);

        JButton detailsBtn = createStyledButton("📄 View Details", INFO_COLOR);
        detailsBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showComplaintDetails();
            }
        });
        buttonPanel.add(detailsBtn);

        JButton deleteBtn = createStyledButton("🗑️ Delete", DANGER_COLOR);
        deleteBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selectedRow = complaintsTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(panel,
                            "Please select a complaint to delete.",
                            "No Selection",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String complaintId = (String) complaintsTable.getValueAt(selectedRow, 0);
                String title = (String) complaintsTable.getValueAt(selectedRow, 1);

                int confirm = JOptionPane.showConfirmDialog(panel,
                        "Are you sure you want to delete this complaint?\n\n" +
                                "ID: " + complaintId + "\nTitle: " + title,
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);

                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        system.deleteComplaint(complaintId);
                        JOptionPane.showMessageDialog(panel,
                                "Complaint deleted successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);

                        // Refresh the table
                        refreshComplaintsTable();
                    } catch (GrievanceException ex) {
                        JOptionPane.showMessageDialog(panel,
                                "Error: " + ex.getMessage(),
                                "Delete Failed",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
        buttonPanel.add(deleteBtn);

        JButton refreshBtn = createStyledButton("🔄 Refresh", ACCENT_COLOR);
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                refreshComplaintsTable();
            }
        });
        buttonPanel.add(refreshBtn);

        JButton exportBtn = createStyledButton("💾 Export My Data", SUCCESS_COLOR);
        exportBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                exportStudentComplaintsToCSV();
            }
        });
        buttonPanel.add(exportBtn);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshComplaintsTable() {
        complaintsTableModel.setRowCount(0);
        if (currentStudentId != null) {
            List<Complaint> complaints = system.getComplaintsByStudent(currentStudentId);
            for (Complaint c : complaints) {
                complaintsTableModel.addRow(c.toTableRow());
            }
        }
    }

    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Enhanced admin header with gradient
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, DANGER_COLOR, w, 0, WARNING_COLOR);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("🔐 Admin Panel");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton logoutBtn = createStyledButton("Logout", HEADER_BG);
        logoutBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setTitle("Complaint Management System for Students");
                restoreDefaultIcon();
                cardLayout.show(mainPanel, "LOGIN");
            }
        });
        headerPanel.add(logoutBtn, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        String[] columns = { "ID", "Student", "Title", "Category", "Priority", "Status", "Submitted", "Resolved",
                "Department" };
        final DefaultTableModel adminTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        final JTable adminTable = new JTable(adminTableModel);
        adminTable.setRowHeight(28);
        adminTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        adminTable.setSelectionBackground(WARNING_LIGHT);
        adminTable.setSelectionForeground(DARK_TEXT);
        adminTable.setShowGrid(false);
        adminTable.setIntercellSpacing(new Dimension(0, 0));

        // Custom header renderer with bold black text
        adminTable.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value.toString());
                label.setFont(new Font("Segoe UI", Font.BOLD, 16));
                label.setForeground(Color.BLACK);
                label.setBackground(new Color(240, 240, 240));
                label.setOpaque(true);
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 1, 2, 1, Color.GRAY),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)));
                label.setHorizontalAlignment(JLabel.CENTER);
                return label;
            }
        });
        adminTable.getTableHeader().setPreferredSize(new Dimension(0, 40));
        adminTable.getTableHeader().setReorderingAllowed(false);

        // Set custom column widths for better display
        adminTable.getColumnModel().getColumn(0).setPreferredWidth(80); // ID
        adminTable.getColumnModel().getColumn(1).setPreferredWidth(120); // Student
        adminTable.getColumnModel().getColumn(2).setPreferredWidth(180); // Title
        adminTable.getColumnModel().getColumn(3).setPreferredWidth(120); // Category
        adminTable.getColumnModel().getColumn(4).setPreferredWidth(80); // Priority
        adminTable.getColumnModel().getColumn(5).setPreferredWidth(140); // Status
        adminTable.getColumnModel().getColumn(6).setPreferredWidth(140); // Submitted
        adminTable.getColumnModel().getColumn(7).setPreferredWidth(140); // Resolved
        adminTable.getColumnModel().getColumn(8).setPreferredWidth(150); // Department

        // Initially load all complaints without grouping
        for (Complaint c : system.getAllComplaints()) {
            Student student = system.getStudent(c.getStudentId());
            String studentName = student != null ? student.getName() : c.getStudentId();

            String resolvedDate = c.getResolutionDate() != null
                    ? c.getResolutionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    : "-";

            adminTableModel.addRow(new Object[] {
                    c.getComplaintId(),
                    studentName,
                    c.getTitle(),
                    c.getCategory(),
                    c.getPriorityString(),
                    c.getStatus(),
                    c.getSubmissionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    resolvedDate,
                    c.getAssignedDepartment().replace("_", " ")
            });
        }

        // Add double-click listener to view details in admin panel
        adminTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = adminTable.getSelectedRow();
                    if (row >= 0) {
                        String complaintId = (String) adminTable.getValueAt(row, 0);
                        showAdminComplaintDetails(complaintId);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(adminTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(BG_COLOR);

        JButton updateBtn = createStyledButton("✏️ Update Status", WARNING_COLOR);
        updateBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = adminTable.getSelectedRow();
                if (row >= 0) {
                    String complaintId = (String) adminTable.getValueAt(row, 0);
                    showUpdateStatusDialog(complaintId, adminTableModel);
                } else {
                    showError("Please select a complaint");
                }
            }
        });
        buttonPanel.add(updateBtn);

        JButton statsBtn = createStyledButton("📊 View Statistics", INFO_COLOR);
        statsBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showStatistics();
            }
        });
        buttonPanel.add(statsBtn);

        JButton refreshBtn = createStyledButton("🔄 Refresh", ACCENT_COLOR);
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Fetch complaints from server (preferred) or fall back to local DB
                fetchAllComplaintsFromServer(adminTableModel);
            }
        });
        buttonPanel.add(refreshBtn);

        JButton exportBtn = createStyledButton("💾 Export Report", SUCCESS_COLOR);
        exportBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                exportComplaintsToCSV();
            }
        });
        buttonPanel.add(exportBtn);

        // Group By dropdown and button
        JLabel groupByLabel = new JLabel("Group By:");
        groupByLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        groupByLabel.setForeground(DARK_TEXT);
        buttonPanel.add(groupByLabel);

        String[] groupOptions = { "None", "Date", "Month", "Year", "Category", "Status", "Priority" };
        final JComboBox<String> groupByCombo = new JComboBox<>(groupOptions);
        groupByCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        groupByCombo.setBackground(Color.WHITE);
        groupByCombo.setPreferredSize(new Dimension(120, 35));
        groupByCombo.setSelectedItem("None");
        // Apply grouping automatically when selection changes
        groupByCombo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String groupBy = (String) groupByCombo.getSelectedItem();
                // Run on EDT to safely update the table model
                SwingUtilities.invokeLater(() -> applyGrouping(adminTableModel, adminTable, groupBy));
            }
        });
        buttonPanel.add(groupByCombo);

        JButton applyGroupBtn = createStyledButton("📊 Apply", PRIMARY_COLOR);
        applyGroupBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String groupBy = (String) groupByCombo.getSelectedItem();
                applyGrouping(adminTableModel, adminTable, groupBy);
            }
        });
        // Make the apply button more compact so it remains visible alongside other controls
        applyGroupBtn.setPreferredSize(new Dimension(100, 35));
        buttonPanel.add(applyGroupBtn);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void showComplaintDetails() {
        int row = complaintsTable.getSelectedRow();
        if (row >= 0) {
            String complaintId = (String) complaintsTable.getValueAt(row, 0);
            Complaint c = system.getComplaint(complaintId);
            if (c != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                String details = String.format(
                        "Complaint ID: %s\nTitle: %s\nCategory: %s\nPriority: %s\nStatus: %s\n\nDescription:\n%s\n\nDepartment: %s\nSubmitted: %s%s%s",
                        c.getComplaintId(), c.getTitle(), c.getCategory(), c.getPriorityString(), c.getStatus(),
                        c.getDescription(), c.getAssignedDepartment().replace("_", " "),
                        c.getSubmissionDate().format(formatter),
                        c.getResolutionDate() != null ? "\nResolved: " + c.getResolutionDate().format(formatter) : "",
                        c.getFeedback() != null ? "\n\nFeedback:\n" + c.getFeedback() : "");
                JTextArea textArea = new JTextArea(details);
                textArea.setEditable(false);
                textArea.setWrapStyleWord(true);
                textArea.setLineWrap(true);
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(500, 400));
                JOptionPane.showMessageDialog(this, scrollPane, "Complaint Details", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            showError("Please select a complaint");
        }
    }

    private void showAdminComplaintDetails(String complaintId) {
        Complaint c = system.getComplaint(complaintId);
        if (c != null) {
            Student student = system.getStudent(c.getStudentId());
            String studentName = student != null ? student.getName() : c.getStudentId();
            String studentDept = student != null ? student.getDepartment() : "Unknown";
            String studentEmail = student != null ? student.getEmail() : "Unknown";
            String studentContact = student != null ? student.getContactNumber() : "Unknown";

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            String details = String.format(
                    "=== Complaint Details ===\n\n" +
                            "Complaint ID: %s\n" +
                            "Title: %s\n" +
                            "Category: %s\n" +
                            "Priority: %s\n" +
                            "Status: %s\n\n" +
                            "Description:\n%s\n\n" +
                            "=== Student Information ===\n\n" +
                            "Student ID: %s\n" +
                            "Name: %s\n" +
                            "Department: %s\n" +
                            "Email: %s\n" +
                            "Contact: %s\n\n" +
                            "=== Processing Information ===\n\n" +
                            "Assigned Department: %s\n" +
                            "Submitted: %s%s%s",
                    c.getComplaintId(), c.getTitle(), c.getCategory(), c.getPriorityString(), c.getStatus(),
                    c.getDescription(),
                    c.getStudentId(), studentName, studentDept, studentEmail, studentContact,
                    c.getAssignedDepartment().replace("_", " "),
                    c.getSubmissionDate().format(formatter),
                    c.getResolutionDate() != null ? "\nResolved: " + c.getResolutionDate().format(formatter) : "",
                    c.getFeedback() != null ? "\n\nFeedback:\n" + c.getFeedback() : "");
            JTextArea textArea = new JTextArea(details);
            textArea.setEditable(false);
            textArea.setWrapStyleWord(true);
            textArea.setLineWrap(true);
            textArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 500));
            JOptionPane.showMessageDialog(this, scrollPane, "Admin - Complaint Details",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showUpdateStatusDialog(String complaintId, final DefaultTableModel model) {
        String[] statuses = { "SUBMITTED", "IN_PROGRESS", "UNDER_REVIEW", "RESOLVED", "CLOSED" };
        final JComboBox<String> statusCombo = new JComboBox<>(statuses);
        final JTextArea feedbackArea = new JTextArea(5, 30);
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("New Status:"), gbc);
        gbc.gridy++;
        panel.add(statusCombo, gbc);
        gbc.gridy++;
        panel.add(new JLabel("Feedback (optional):"), gbc);
        gbc.gridy++;
        panel.add(new JScrollPane(feedbackArea), gbc);

        int result = JOptionPane.showConfirmDialog(this, panel, "Update Complaint Status",
                JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String newStatus = (String) statusCombo.getSelectedItem();
            String feedback = feedbackArea.getText().trim();

            // Try to update via server API first
            boolean ok = updateStatusOnServer(complaintId, newStatus, feedback);
            if (ok) {
                // refresh table from server
                fetchAllComplaintsFromServer(model);
                showSuccess("Complaint status updated successfully (via server)!");
            } else {
                // fallback to local update
                system.updateStatus(complaintId, newStatus, feedback);

                // Refresh the admin table from local DB
                model.setRowCount(0);
                for (Complaint c : system.getAllComplaints()) {
                    Student student = system.getStudent(c.getStudentId());
                    String studentName = student != null ? student.getName() : c.getStudentId();

                    String resolvedDate = c.getResolutionDate() != null
                            ? c.getResolutionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                            : "-";

                    model.addRow(new Object[] {
                            c.getComplaintId(),
                            studentName,
                            c.getTitle(),
                            c.getCategory(),
                            c.getPriorityString(),
                            c.getStatus(),
                            c.getSubmissionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                            resolvedDate,
                            c.getAssignedDepartment().replace("_", " ")
                    });
                }

                showSuccess("Complaint status updated locally (server unavailable).");
            }
        }
    }

    private void showStatistics() {
        Map<String, Long> stats = system.getStatusStats();
        StringBuilder sb = new StringBuilder();
        sb.append("=== System Statistics ===\n\n");
        sb.append("Total Complaints: ").append(system.getAllComplaints().size()).append("\n\n");
        sb.append("Status Breakdown:\n");

        for (Map.Entry<String, Long> entry : stats.entrySet()) {
            sb.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "System Statistics", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showHelp() {
        String helpText = "=== Grievance Redressal System Help ===\n\n" +
                "1. Submit Complaint: File a new grievance by providing title, category, and description.\n\n" +
                "2. View Complaints: Track all your submitted complaints and their current status.\n\n" +
                "3. Notifications: Check updates and status changes for your complaints.\n\n" +
                "4. Categories Available:\n" +
                "   - ACADEMIC: Issues related to courses, exams, grades\n" +
                "   - FACILITIES: Infrastructure and maintenance issues\n" +
                "   - HARASSMENT: Any form of harassment or bullying\n" +
                "   - DISCRIMINATION: Discrimination based on any grounds\n" +
                "   - SAFETY: Security and safety concerns\n" +
                "   - HOSTEL: Hostel-related issues\n" +
                "   - LIBRARY: Library facilities and services\n" +
                "   - TRANSPORT: Transportation-related issues\n\n" +

                "5. Priority Levels:\n" +
                "   - HIGH: Harassment, Safety, Discrimination (resolved urgently)\n" +

                "   - MEDIUM: Academic, Facilities\n" +
                "   - LOW: Other categories\n\n" +
                "For further assistance, contact: support@university.edu";

        JTextArea textArea = new JTextArea(helpText);
        textArea.setEditable(false);
        textArea.setWrapStyleWord(true);
        textArea.setLineWrap(true);
        textArea.setFont(new Font("Arial", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 500));
        JOptionPane.showMessageDialog(this, scrollPane, "Help & Support", JOptionPane.INFORMATION_MESSAGE);
    }

    // Show notifications for current student
    private void showNotifications() {
        if (currentStudentId == null) {
            showInfo("Please login as a student to view notifications.");
            return;
        }
        List<String> notes = system.getNotifications(currentStudentId);
        if (notes.isEmpty()) {
            showInfo("No notifications available.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (String n : notes) sb.append(n).append("\n\n");
        JTextArea ta = new JTextArea(sb.toString());
        ta.setEditable(false);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(600, 400));
        JOptionPane.showMessageDialog(this, sp, "Notifications", JOptionPane.INFORMATION_MESSAGE);
    }

    // Fetch all complaints from web server (TSV) and populate admin table model
    private void fetchAllComplaintsFromServer(final DefaultTableModel model) {
        new Thread(() -> {
            try {
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(SERVER_URL + "/api/all-complaints-csv"))
                        .header("X-Admin-Token", ADMIN_API_TOKEN)
                        .GET().build();
                HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() == 200) {
                    String body = resp.body();
                    List<String[]> rows = parseTSV(body);
                    SwingUtilities.invokeLater(() -> {
                        model.setRowCount(0);
                        for (int i = 1; i < rows.size(); i++) {
                            String[] cols = rows.get(i);
                if (cols.length < 10) continue;
                            String id = cols[0];
                            String studentId = cols[1];
                            String title = cols[2];
                            String category = cols[4];
                            String priority = cols[6];
                            String status = cols[5];
                String date = cols[7];
                String resolved = cols[8] == null || cols[8].isEmpty() ? "-" : cols[8];
                String assignedDept = cols[9];

                            Student student = system.getStudent(studentId);
                            String studentName = student != null ? student.getName() : studentId;

                model.addRow(new Object[] { id, studentName, title, category, priority, status, date, resolved,
                    assignedDept.replace("_", " ") });
                        }
                    });
                } else {
                    SwingUtilities.invokeLater(() -> showError("Server returned: " + resp.statusCode()));
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                SwingUtilities.invokeLater(() -> showError("Could not contact server: " + ex.getMessage()));
            }
        }).start();
    }

    private List<String[]> parseTSV(String tsv) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new StringReader(tsv))) {
            String line;
            while ((line = br.readLine()) != null) {
                rows.add(line.split("\t", -1));
            }
        }
        return rows;
    }

    // Update status by calling server API; returns true if server updated successfully
    private boolean updateStatusOnServer(String complaintId, String status, String feedback) {
        try {
            String body = "complaintId=" + java.net.URLEncoder.encode(complaintId, "UTF-8")
                    + "&status=" + java.net.URLEncoder.encode(status, "UTF-8")
                    + "&feedback=" + java.net.URLEncoder.encode(feedback == null ? "" : feedback, "UTF-8");
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(SERVER_URL + "/api/update-status"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("X-Admin-Token", ADMIN_API_TOKEN)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            return resp.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete complaint via server API
    private boolean deleteComplaintOnServer(String complaintId) {
        try {
            String body = "complaintId=" + java.net.URLEncoder.encode(complaintId, "UTF-8");
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(SERVER_URL + "/api/delete-complaint"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("X-Admin-Token", ADMIN_API_TOKEN)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            return resp.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void showRegisterDialog() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));

        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        final JTextField studentIdField = new JTextField();

        final JTextField nameField = new JTextField();
        final JTextField emailField = new JTextField();
        
    // Departments used by the Complaint Management System (Ramapuram, Chennai)
        String[] departments = {
            "Computer Science and Engineering (CSE)",
            "Information Technology (IT)",
            "Artificial Intelligence and Data Science (AI&DS)",
            "Computer Science and Business Systems (CSBS)",

            "Electronics and Communication Engineering (ECE)",
            "Electrical and Electronics Engineering (EEE)",
            "Mechanical Engineering (MECH)",
            "Civil Engineering (CIVIL)",
            "M.E. Computer Science and Engineering",
            "M.E. Applied Electronics",
            "MBA"
        };
        final JComboBox<String> deptCombo = new JComboBox<>(departments);
        deptCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        final JTextField contactField = new JTextField();
        final JPasswordField passwordField = new JPasswordField();

        panel.add(new JLabel("Student ID:"));
        panel.add(studentIdField);

        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Department:"));
        panel.add(deptCombo);
        panel.add(new JLabel("Contact Number:"));
        panel.add(contactField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Register New Student", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String password = new String(passwordField.getPassword());
                if (password.isEmpty()) {
                    showError("Password cannot be empty!");

                    return;
                }
                system.registerStudent(
                        studentIdField.getText().trim(),
                        nameField.getText().trim(),
                        emailField.getText().trim(),
                        (String) deptCombo.getSelectedItem(),
                        contactField.getText().trim(),
                        password);
                showSuccess("Student registered successfully! You can now login.");
            } catch (GrievanceException e) {
                showError(e.getMessage());
            }
        }
    }

    private boolean validateComplaint(String title, String description) {
        if (title == null || title.trim().isEmpty()) {
            showError("Complaint title cannot be empty!");
            return false;
        }
        if (description == null || description.trim().isEmpty()) {
            showError("Complaint description cannot be empty!");
            return false;
        }
        if (title.length() < 5) {
            showError("Complaint title must be at least 5 characters!");
            return false;
        }
        if (description.length() < 10) {
            showError("Complaint description must be at least 10 characters!");
            return false;
        }
        return true;
    }

    private void updatePriorityIndicator(JLabel label, String category) {
        if (category == null)
            category = "ACADEMIC";

        String priority;
        Color color;
        String emoji;

        if (category.equalsIgnoreCase("HARASSMENT") || category.equalsIgnoreCase("SAFETY") ||
                category.equalsIgnoreCase("DISCRIMINATION")) {
            priority = "HIGH";
            color = DANGER_COLOR;
            emoji = "🔴";
        } else if (category.equalsIgnoreCase("ACADEMIC") || category.equalsIgnoreCase("FACILITIES")) {
            priority = "MEDIUM";
            color = WARNING_COLOR;
            emoji = "🟡";
        } else {
            priority = "LOW";
            color = SUCCESS_COLOR;
            emoji = "🟢";
        }

        label.setText(emoji + " " + priority + " Priority");
        label.setForeground(color);
    }

    private void applyGrouping(DefaultTableModel model, JTable table, String groupBy) {
        model.setRowCount(0);
        List<Complaint> allComplaints = system.getAllComplaints();

        if (groupBy.equals("None")) {
            // Display all complaints without grouping
            for (Complaint c : allComplaints) {
                Student student = system.getStudent(c.getStudentId());
                String studentName = student != null ? student.getName() : c.getStudentId();

                String resolvedDate = c.getResolutionDate() != null
                        ? c.getResolutionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                        : "-";

                model.addRow(new Object[] {
                        c.getComplaintId(),
                        studentName,
                        c.getTitle(),
                        c.getCategory(),
                        c.getPriorityString(),
                        c.getStatus(),
                        c.getSubmissionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                        resolvedDate,
                        c.getAssignedDepartment().replace("_", " ")
                });
            }
        } else {
            // Group complaints by selected criteria
            Map<String, List<Complaint>> groupedComplaints = new LinkedHashMap<>();

            // Determine grouping key for each complaint
            for (Complaint c : allComplaints) {
                String groupKey = "";

                if (groupBy.equals("Date")) {
                    groupKey = c.getSubmissionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                } else if (groupBy.equals("Month")) {
                    groupKey = c.getSubmissionDate().format(DateTimeFormatter.ofPattern("yyyy-MM (MMMM)"));
                } else if (groupBy.equals("Year")) {
                    groupKey = c.getSubmissionDate().format(DateTimeFormatter.ofPattern("yyyy"));
                } else if (groupBy.equals("Category")) {
                    groupKey = c.getCategory();
                } else if (groupBy.equals("Status")) {
                    groupKey = c.getStatus();
                } else if (groupBy.equals("Priority")) {
                    groupKey = c.getPriorityString();
                }

                groupedComplaints.putIfAbsent(groupKey, new ArrayList<>());
                groupedComplaints.get(groupKey).add(c);
            }

            // Sort groups
            List<String> sortedKeys = new ArrayList<>(groupedComplaints.keySet());
            if (groupBy.equals("Date") || groupBy.equals("Month") || groupBy.equals("Year")) {
                Collections.sort(sortedKeys, Collections.reverseOrder()); // Most recent first
            } else {
                Collections.sort(sortedKeys); // Alphabetical for Category/Status/Priority
            }

            // Display grouped data with enhanced styling
            for (String groupKey : sortedKeys) {
                List<Complaint> groupComplaints = groupedComplaints.get(groupKey);

                // Add group header row with emoji icons
                String emoji = getGroupEmoji(groupBy, groupKey);
                String groupLabel = emoji + " " + groupKey + " (" + groupComplaints.size() + " complaint"
                        + (groupComplaints.size() > 1 ? "s" : "") + ")";
                model.addRow(new Object[] {
                        "═══════",
                        groupLabel,
                        "═══════",
                        "═══════",
                        "═══════",
                        "═══════",
                        "═══════",
                        "═══════",
                        "═══════"
                });

                // Sort complaints within group by submission date (newest first)
                Collections.sort(groupComplaints, new Comparator<Complaint>() {
                    public int compare(Complaint c1, Complaint c2) {
                        return c2.getSubmissionDate().compareTo(c1.getSubmissionDate());
                    }
                });

                // Add complaints in this group with indentation
                for (Complaint c : groupComplaints) {
                    Student student = system.getStudent(c.getStudentId());
                    String studentName = student != null ? student.getName() : c.getStudentId();

                    String resolvedDate = c.getResolutionDate() != null
                            ? c.getResolutionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                            : "-";

                    model.addRow(new Object[] {
                            "  " + c.getComplaintId(),
                            studentName,
                            c.getTitle(),
                            c.getCategory(),
                            c.getPriorityString(),
                            c.getStatus(),
                            c.getSubmissionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                            resolvedDate,
                            c.getAssignedDepartment().replace("_", " ")
                    });
                }

                // Add separator row after each group
                model.addRow(new Object[] { "", "", "", "", "", "", "", "", "" });
            }

            showInfo("📊 Grouping Applied\n\n" +
                    "Grouped by: " + groupBy + "\n" +
                    "Total groups: " + groupedComplaints.size() + "\n" +
                    "Total complaints: " + allComplaints.size());
        }

        // Add custom cell renderer to highlight group headers
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // Check if this is a group header row
                String firstCol = table.getValueAt(row, 0).toString();
                if (firstCol.contains("═══")) {
                    c.setBackground(new Color(52, 152, 219, 30)); // Light blue background
                    c.setForeground(new Color(44, 62, 80));
                    setFont(new Font("Segoe UI", Font.BOLD, 14));
                    setHorizontalAlignment(column == 1 ? JLabel.LEFT : JLabel.CENTER);
                } else if (firstCol.trim().isEmpty()) {
                    c.setBackground(new Color(236, 240, 241)); // Separator row
                } else {
                    c.setBackground(isSelected ? new Color(247, 220, 111) : Color.WHITE);
                    c.setForeground(new Color(44, 62, 80));
                    setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    setHorizontalAlignment(JLabel.LEFT);
                }

                return c;
            }
        });
    }

    private String getGroupEmoji(String groupBy, String groupKey) {
        switch (groupBy) {
            case "Date":
            case "Month":
            case "Year":
                return "📅";
            case "Category":
                switch (groupKey) {
                    case "ACADEMIC":
                        return "📚";
                    case "FACILITIES":
                        return "🏢";
                    case "HARASSMENT":
                        return "⚠️";
                    case "DISCRIMINATION":
                        return "⚖️";
                    case "SAFETY":
                        return "🛡️";
                    case "HOSTEL":
                        return "🏠";
                    case "LIBRARY":
                        return "📖";
                    case "TRANSPORT":
                        return "🚌";
                    default:
                        return "📂";
                }
            case "Status":
                switch (groupKey) {
                    case "SUBMITTED":
                        return "📝";
                    case "IN_PROGRESS":
                        return "⏳";
                    case "UNDER_REVIEW":
                        return "🔍";
                    case "RESOLVED":
                        return "✅";
                    case "CLOSED":
                        return "🔒";
                    default:
                        return "📋";
                }
            case "Priority":
                switch (groupKey) {
                    case "HIGH":
                        return "🔴";
                    case "MEDIUM":
                        return "🟡";
                    case "LOW":
                        return "🟢";
                    default:
                        return "⚪";
                }
            default:
                return "📊";
        }
    }

    private void exportStudentComplaintsToCSV() {
        if (currentStudentId == null) {
            showError("No student logged in!");
            return;
        }

        try {
            String fileName = "my_complaints_" + currentStudentId + "_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";

            PrintWriter writer = new PrintWriter(new FileWriter(fileName));
            writer.println("Complaint ID,Title,Category,Priority,Status,Submitted Date,Department,Description");

            List<Complaint> myComplaints = system.getComplaintsByStudent(currentStudentId);
            for (Complaint c : myComplaints) {
                writer.println(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                        c.getComplaintId(),
                        c.getTitle().replace("\"", "\"\""),
                        c.getCategory(),
                        c.getPriorityString(),
                        c.getStatus(),
                        c.getSubmissionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                        c.getAssignedDepartment().replace("_", " "),
                        c.getDescription().replace("\"", "\"\"").replace("\n", " ")));
            }
            writer.close();

            String filePath = new java.io.File(fileName).getAbsolutePath();
            showSuccess("Your complaints exported successfully!\n\n" +
                    "File: " + fileName + "\n" +
                    "Location: " + filePath + "\n\n" +
                    "Total complaints exported: " + myComplaints.size());
        } catch (IOException e) {
            showError("Error exporting your complaints: " + e.getMessage());
        }
    }

    private void exportComplaintsToCSV() {
        try {
            String fileName = "admin_complaints_report_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";

            PrintWriter writer = new PrintWriter(new FileWriter(fileName));
            writer.println(
                    "Complaint ID,Student ID,Student Name,Department,Title,Category,Priority,Status,Submitted Date,Assigned Department,Description");

            for (Complaint c : system.getAllComplaints()) {
                Student student = system.getStudent(c.getStudentId());
                String studentName = student != null ? student.getName() : "Unknown";
                String studentDept = student != null ? student.getDepartment() : "Unknown";

                writer.println(
                        String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                                c.getComplaintId(),
                                c.getStudentId(),
                                studentName.replace("\"", "\"\""),
                                studentDept.replace("\"", "\"\""),
                                c.getTitle().replace("\"", "\"\""),
                                c.getCategory(),
                                c.getPriorityString(),
                                c.getStatus(),
                                c.getSubmissionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                                c.getAssignedDepartment().replace("_", " "),
                                c.getDescription().replace("\"", "\"\"").replace("\n", " ")));
            }
            writer.close();

            String filePath = new java.io.File(fileName).getAbsolutePath();
            showSuccess("Admin report exported successfully!\n\n" +
                    "File: " + fileName + "\n" +
                    "Location: " + filePath + "\n\n" +
                    "Total complaints exported: " + system.getAllComplaints().size());
        } catch (IOException e) {
            showError("Error exporting report: " + e.getMessage());
        }
    }

    private JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 40));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(color.darker());
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(color);
            }
        });

        return btn;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                GrievanceRedressalApp app = new GrievanceRedressalApp();
                app.setVisible(true);
            }
        });
    }
}
