import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.table.DefaultTableCellRenderer;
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

    static int determinePriority(String category) {
        if (category.equalsIgnoreCase("HARASSMENT") || category.equalsIgnoreCase("SAFETY") ||
                category.equalsIgnoreCase("DISCRIMINATION"))
            return 1;
        if (category.equalsIgnoreCase("ACADEMIC") || category.equalsIgnoreCase("INFRASTRUCTURE") || category.equalsIgnoreCase("FACILITIES"))
            return 2;
        return 3;
    }

    static String assignDepartment(String category) {
        switch (category.toUpperCase()) {
            case "ACADEMIC":
                return "ACADEMIC_AFFAIRS";
            case "INFRASTRUCTURE":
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
    private final Map<String,List<String>> notifications = new HashMap<>();
    private static final String DB_URL = "jdbc:sqlite:" + System.getProperty("grievance.db","grievance.db");
    private static final String ADMIN_PASSWORD_HASH = hashPassword("admin123");
    static final String[] CATEGORIES = {"ACADEMIC", "INFRASTRUCTURE", "FACILITIES", "HOSTEL", "LIBRARY",
            "TRANSPORT", "CANTEEN", "SPORTS", "ADMINISTRATIVE", "FINANCIAL", "HARASSMENT",
            "DISCRIMINATION", "SAFETY", "OTHER"};
    static final String[] STATUSES = {"SUBMITTED", "PENDING", "UNDER_REVIEW", "IN_PROGRESS", "RESOLVED", "CLOSED"};
    static final String[] DEPARTMENTS = {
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
    private Connection conn;

    public GrievanceRedressalSystem() {
        students = new HashMap<>();
        complaints = new HashMap<>();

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

            stmt.execute("CREATE TABLE IF NOT EXISTS case_sequence (id INTEGER PRIMARY KEY, last_number INTEGER NOT NULL)");
            stmt.execute("INSERT OR IGNORE INTO case_sequence VALUES (1,0)");
            stmt.execute("UPDATE case_sequence SET last_number=max(last_number, " +
                    "(SELECT coalesce(max(cast(substr(complaint_id,2) AS integer)),0) FROM complaints)) WHERE id=1");
            stmt.close();

            System.out.println("✅ Database initialized successfully!");

        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("The SQLite driver is missing from the classpath.",e);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not open the complaint database.",e);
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

    void loadData() {
        try (Statement stmt = conn.createStatement()) {
            students.clear();
            complaints.clear();
            notifications.clear();
            // Load students from database
            String selectStudents = "SELECT * FROM students";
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

            }
            rs.close();

            // Load notifications from database
            String selectNotifications = "SELECT * FROM notifications ORDER BY timestamp DESC, id DESC";
            rs = stmt.executeQuery(selectNotifications);

            while (rs.next()) {
                String notification = "[" + rs.getString("timestamp") + "] " +
                        rs.getString("student_id") + ": " +
                        rs.getString("message");
                notifications.computeIfAbsent(rs.getString("student_id"), key -> new ArrayList<>()).add(notification);
            }
            rs.close();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not refresh records", e);
        }
    }

    public void registerStudent(String studentId, String name, String email, String department,
            String contactNumber, String password) throws GrievanceException {
        if (studentId.isBlank() || studentId.equalsIgnoreCase("ADMIN") || studentId.length() > 64 ||
                name.isBlank() || department.isBlank() || contactNumber.isBlank() ||
                !email.matches("[^@ ]+@[^@ ]+[.][^@ ]+") || password.isBlank() || password.length() < 6)
            throw new GrievanceException("Use a valid student ID, email and password of at least 6 characters. Complete all fields.");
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
        return submitComplaint(studentId, title, description, category, Complaint.determinePriority(category));
    }

    public String submitComplaint(String studentId, String title, String description, String category, int priority)
            throws GrievanceException {
        if (title.isBlank() || description.isBlank() || title.length() > 150 || description.length() > 5000 ||
                !Arrays.asList(CATEGORIES).contains(category) || priority < 1 || priority > 3)
            throw new GrievanceException("Check the title, description, category and priority.");
        if (!students.containsKey(studentId)) {
            throw new GrievanceException("Student not found. Please register first.");
        }

        Student student = students.get(studentId);
        String complaintId;
        try (Statement stmt = conn.createStatement();
             ResultSet row = stmt.executeQuery("UPDATE case_sequence SET last_number=last_number+1 WHERE id=1 RETURNING last_number")) {
            row.next();
            complaintId = String.format(Locale.ROOT, "C%03d", row.getLong(1));
        } catch (SQLException ex) {
            throw new GrievanceException("Could not allocate a case number. Please retry.");
        }
        Complaint complaint = new Complaint(complaintId, studentId, title, description, category);

        complaint.setPriority(Math.min(priority, Complaint.determinePriority(category)));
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
        if (complaint == null || !Arrays.asList(STATUSES).contains(status))
            throw new IllegalArgumentException("Check the case reference and status.");
        LocalDateTime resolved = complaint.getResolutionDate();
        if (status.equals("RESOLVED") && resolved == null) resolved = LocalDateTime.now();
        if (!status.equals("RESOLVED") && !status.equals("CLOSED")) resolved = null;
        if (feedback == null) feedback = complaint.getFeedback();
        try (PreparedStatement stmt = conn.prepareStatement(
                "UPDATE complaints SET status=?, feedback=?, resolution_date=? WHERE complaint_id=?")) {
            stmt.setString(1, status);
            stmt.setString(2, feedback);
            stmt.setString(3, resolved == null ? null : resolved.toString());
            stmt.setString(4, complaintId);
            if (stmt.executeUpdate() != 1) throw new IllegalArgumentException("This complaint no longer exists.");
            complaint.setStatus(status);
            complaint.setFeedback(feedback);
            complaint.setResolutionDate(resolved);
            sendNotification(complaint.getStudentId(), "Complaint " + complaintId + " updated to " + status.replace('_',' '));
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save changes. Refresh and try again.", e);
        }
    }

    private void sendNotification(String studentId, String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String notification = "[" + timestamp + "] " + studentId + ": " + message;
        notifications.computeIfAbsent(studentId, key -> new ArrayList<>()).add(0, notification);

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
        return new ArrayList<>(notifications.getOrDefault(studentId, List.of()));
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

public class GrievanceRedressalApp extends JFrame {
    private static final Color INK = new Color(0x1C2E24), GREEN = new Color(0x405D30),
            PAPER = new Color(0xF6F7F2), LINE = new Color(0xD3DCD0), QUIET = new Color(0x55645B);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final GrievanceRedressalSystem system = new GrievanceRedressalSystem();
    private String user;
    private boolean admin;
    private JTable table;
    private JTextField search;
    private JComboBox<String> status, category, priority, group;
    private JLabel count, totals;
    private final List<Complaint> visible = new ArrayList<>();

    public GrievanceRedressalApp() {
        super("Campus desk · Student complaints");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(area.width, 960), Math.min(area.height, 580)));
        setSize(Math.min(area.width, 1180), Math.min(area.height, 744));
        setLocationRelativeTo(null);
        File icon = new File("../app-icon-64.png");
        if (icon.exists()) setIconImage(new ImageIcon(icon.getPath()).getImage());
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent event) { system.closeConnection(); }
        });
        if (system.getAllStudents().isEmpty()) {
            try {
                system.registerStudent("S001","Alice Johnson","alice@university.edu","Computer Science","9876543210","pass123");
                system.registerStudent("S002","Bob Smith","bob@university.edu","Electrical Engineering","9876543211","pass123");
                system.registerStudent("S003","Carol Brown","carol@university.edu","Mechanical Engineering","9876543212","pass123");
            } catch (GrievanceException ex) { error(ex.getMessage()); }
        }
        login("");
    }

    private static Font font(int size, boolean bold) {
        return new Font("Segoe UI",bold ? Font.BOLD : Font.PLAIN,size);
    }

    private static JLabel label(String text, int size, boolean bold) {
        JLabel l = new JLabel();
        l.putClientProperty("html.disable",true);
        l.setText(text);
        l.setFont(font(size,bold));
        l.setForeground(INK);
        return l;
    }

    private static JPanel panel(LayoutManager layout, Color bg, int padding) {
        JPanel p = new JPanel(layout);
        p.setBackground(bg);
        p.setBorder(new EmptyBorder(padding,padding,padding,padding));
        return p;
    }

    private static JPanel row(Component... items) {
        JPanel p = panel(new FlowLayout(FlowLayout.LEFT,8,0),PAPER,0);
        p.setOpaque(false);
        for (Component item : items) p.add(item);
        return p;
    }

    private static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setBackground(Color.WHITE);
        b.setForeground(INK);
        b.setFont(font(14,true));
        b.setBorder(new CompoundBorder(new LineBorder(LINE),new EmptyBorder(9,14,9,14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI(){
            protected void paintButtonPressed(Graphics g,AbstractButton button) {
                g.setColor(button.getBackground().darker());
                g.fillRect(0,0,button.getWidth(),button.getHeight());
            }
            protected void paintFocus(Graphics g,AbstractButton button,Rectangle view,Rectangle text,Rectangle icon) {
                g.setColor(button.getForeground());
                g.drawRect(4,4,button.getWidth()-9,button.getHeight()-9);
            }
        });
        return b;
    }

    private static JButton primary(String text, Runnable action) {
        JButton b = button(text,action);
        b.setBackground(GREEN);
        b.setForeground(Color.WHITE);
        b.setBorder(new CompoundBorder(new LineBorder(GREEN),new EmptyBorder(9,16,9,16)));
        return b;
    }

    private static JTextField input(boolean secret) {
        JTextField field = secret ? new JPasswordField(20) : new JTextField(20);
        field.setBorder(new CompoundBorder(new LineBorder(new Color(0xABB9AC)),new EmptyBorder(8,12,8,12)));
        return field;
    }

    private static JTextArea area(String text, int rows) {
        JTextArea box = new JTextArea(text,rows,34);
        box.setLineWrap(true);
        box.setWrapStyleWord(true);
        box.setMargin(new Insets(8,12,8,12));
        box.setCaretPosition(0);
        return box;
    }

    private static JPanel form(Object... items) {
        JPanel p = panel(new GridBagLayout(),Color.WHITE,12);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.gridx = 0;
        g.gridy = 0;
        for (int i=0; i<items.length; i++) {
            Object item = items[i];
            if (item instanceof String name) {
                JLabel l = label(name,14,true);
                l.setLabelFor((Component)items[i+1]);
                item = l;
            }
            g.insets = new Insets(0,0,item instanceof JLabel ? 6 : 12,0);
            p.add((Component)item,g);
            g.gridy++;
        }
        return p;
    }

    private void display(JPanel content, Component... actions) {
        JPanel root = panel(new BorderLayout(),PAPER,0);
        JPanel bar = panel(new BorderLayout(),Color.WHITE,16);
        JLabel brand = label("  Campus desk",22,true);
        brand.setForeground(GREEN);
        bar.add(brand,BorderLayout.WEST);
        bar.add(row(actions),BorderLayout.EAST);
        root.add(bar,BorderLayout.NORTH);
        root.add(content);
        setContentPane(root);
        revalidate();
        repaint();
    }

    private void login(String id) {
        user = null;
        admin = false;
        visible.clear();
        table = null;
        setTitle("Campus desk · Student complaints");
        JPanel body = panel(new GridBagLayout(),PAPER,16);
        JTextField account = input(false);
        account.setText(id);
        JPasswordField password = (JPasswordField)input(true);
        JLabel message = label("Use your student or administrator ID",14,false);
        JButton submit = primary("Sign in", () -> {
            system.loadData();
            String name = account.getText().strip();
            String pass = new String(password.getPassword());
            password.setText("");
            if ("ADMIN".equals(name) ? system.authenticateAdmin(pass) : system.authenticateStudent(name,pass)) {
                user = name;
                admin = "ADMIN".equals(name);
                dashboard();
            } else {
                message.setForeground(new Color(0xA32B28));
                message.setText("Check your ID and password");
                password.requestFocusInWindow();
            }
        });
        JPanel card = form(label("Sign in",30,true),message,Box.createVerticalStrut(16),
                "Account ID",account,"Password",password,submit,button("Create a student account",this::register));
        card.setBorder(new CompoundBorder(new LineBorder(LINE),new EmptyBorder(28,32,20,32)));
        JPanel intro = form(campus(),Box.createVerticalStrut(16),label("Student complaints",34,true),
                label("Report an issue and follow its progress",16,false),Box.createVerticalStrut(32),
                label("Example  ·  C024",14,false),label("Library reading room lighting",19,true),
                Box.createVerticalStrut(8),progress(1,1,1),
                label("Submitted             In progress             Resolved",14,false));
        intro.setBackground(PAPER);
        body.add(intro);
        body.add(Box.createHorizontalStrut(64));
        body.add(card);
        display(body);
        getRootPane().setDefaultButton(submit);
    }

    private static JComponent campus() {
        JComponent drawing = new JComponent() {
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D)graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g.scale(getWidth()/320.0,getHeight()/104.0);
                g.setColor(new Color(0xEBBA6A));
                g.fillOval(202,16,72,72);
                g.setColor(new Color(0xC1CFAC));
                g.fillOval(0,60,320,94);
                g.setColor(PAPER);
                g.fillRect(42,56,236,40);
                g.fillRect(102,40,116,56);
                Polygon roof = new Polygon(new int[]{94,160,226},new int[]{40,10,40},3);
                g.fillPolygon(roof);
                g.setColor(GREEN);
                g.setStroke(new BasicStroke(2));
                g.drawPolygon(roof);
                g.drawOval(155,23,10,10);
                g.drawRect(102,40,116,56);
                g.drawRect(42,56,60,40);
                g.drawRect(218,56,60,40);
                g.drawLine(20,96,300,96);
                for (int x:new int[]{112,130,184,202}) g.fillRect(x,46,6,46);
                for (int x:new int[]{50,68,86,226,244,262}) {
                    g.fillRect(x,64,9,10);
                    g.fillRect(x,80,9,10);
                }
                g.fillRoundRect(148,58,24,46,24,24);
                g.setColor(new Color(0x839A69));
                for (int x:new int[]{24,296}) {
                    g.fillOval(x-12,34,24,54);
                    g.drawLine(x,82,x,96);
                }
                g.dispose();
            }
        };
        drawing.setPreferredSize(new Dimension(320,104));
        return drawing;
    }

    private static JPanel progress(int waiting,int active,int done) {
        JPanel bar = panel(new GridBagLayout(),PAPER,0);
        int[] counts = {waiting,active,done};
        int[] colors = {0x557599,0xCF9033,0x60834A};
        for (int i=0;i<3;i++) {
            if (counts[i]==0) continue;
            GridBagConstraints g = new GridBagConstraints();
            g.weightx = counts[i];
            g.fill = GridBagConstraints.HORIZONTAL;
            g.insets = new Insets(0,0,0,4);
            JPanel segment = panel(new BorderLayout(),new Color(colors[i]),0);
            segment.setPreferredSize(new Dimension(0,8));
            bar.add(segment,g);
        }
        return bar;
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this,message,"Campus desk",JOptionPane.ERROR_MESSAGE);
    }

    private void info(String title, String text) {
        JTextArea content = area(text,13);
        content.setEditable(false);
        JOptionPane.showMessageDialog(this,new JScrollPane(content),title,JOptionPane.PLAIN_MESSAGE);
    }

    private boolean confirm(String title, JPanel fields, String submit) {
        return JOptionPane.showOptionDialog(this,fields,title,JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE,null,new String[]{submit,"Cancel"},submit)==0;
    }

    private void register() {
        JTextField id = input(false), name = input(false), email = input(false), phone = input(false);
        JPasswordField password = (JPasswordField)input(true);
        JComboBox<String> dept = new JComboBox<>(GrievanceRedressalSystem.DEPARTMENTS);
        JPanel fields = form("Student ID",id,"Full name",name,"Email",email,"Department",dept,
                "Phone number",phone,"Password · 6 characters minimum",password);
        while (confirm("Create a student account",fields,"Create account")) {
            try {
                system.loadData();
                system.registerStudent(id.getText().strip(),name.getText().strip(),email.getText().strip(),
                        (String)dept.getSelectedItem(),phone.getText().strip(),new String(password.getPassword()));
                login(id.getText().strip());
                JOptionPane.showMessageDialog(this,"Account created. Sign in with your student ID.");
                return;
            } catch (GrievanceException e) { error(e.getMessage()); }
        }
    }

    private static String human(String raw) {
        return raw.substring(0,1) + raw.substring(1).toLowerCase(Locale.ROOT).replace('_',' ');
    }

    private static JComboBox<String> choices(String first,String... values) {
        JComboBox<String> combo = new JComboBox<>();
        if (first != null) combo.addItem(first);
        for (String v : values) combo.addItem(human(v));
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width+16,38));
        return combo;
    }

    private void dashboard() {
        getRootPane().setDefaultButton(null);
        String heading = admin ? "Complaint queue" : "My complaints";
        setTitle("Campus desk · "+heading);
        JPanel body = panel(new BorderLayout(0,16),PAPER,24);
        JPanel top = panel(new BorderLayout(0,16),PAPER,0);
        JPanel title = panel(new BorderLayout(),PAPER,0);
        title.add(label(heading,32,true),BorderLayout.WEST);
        JPanel actions = row(button("Refresh",this::refresh),button("Export CSV",this::export));
        actions.add(admin ? primary("Update status",this::update) : primary("New complaint",this::submit));
        title.add(actions,BorderLayout.EAST);
        top.add(title,BorderLayout.NORTH);
        totals = label("",16,false);
        top.add(totals);
        search = input(false);
        search.setColumns(11);
        status = choices("All statuses",GrievanceRedressalSystem.STATUSES);
        category = choices("All categories",GrievanceRedressalSystem.CATEGORIES);
        priority = choices("All priorities","HIGH","MEDIUM","LOW");
        group = choices("Group by","DATE","MONTH","YEAR","CATEGORY","STATUS","PRIORITY");
        JPanel filters = row(label("Search",14,true),search,status,category,priority);
        if (admin) filters.add(group);
        filters.add(button("Clear",()->{
            search.setText("");
            for (JComboBox<?> combo : List.of(status,category,priority,group)) combo.setSelectedIndex(0);
        }));
        top.add(filters,BorderLayout.SOUTH);
        body.add(top,BorderLayout.NORTH);
        table = new JTable();
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(44);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        table.setSelectionBackground(new Color(0xDFEBD6));
        table.setSelectionForeground(INK);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(font(14,true));
        table.getTableHeader().setPreferredSize(new Dimension(0,40));
        table.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object value,boolean selected,boolean focus,int r,int col) {
                putClientProperty("html.disable",true);
                super.getTableCellRendererComponent(t,value,selected,focus,r,col);
                setForeground(INK);
                setBorder(new EmptyBorder(0,8,0,8));
                setToolTipText(null);
                if (col==4) setForeground(switch(value.toString()) {
                    case "Resolved","Closed" -> GREEN;
                    case "In progress","Under review" -> new Color(0x79500A);
                    default -> new Color(0x365477);
                });
                if (col==3 && value.equals("High")) setForeground(new Color(0xA32B28));
                setFont(font(14,col==4 || col==1));
                return this;
            }
        });
        table.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount()==2 && table.rowAtPoint(e.getPoint())>=0) details();
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(LINE));
        body.add(scroll);
        count = label("",14,false);
        JButton delete = button("Delete",this::delete);
        delete.setForeground(new Color(0xA32B28));
        JPanel bottom = panel(new BorderLayout(),PAPER,0);
        bottom.add(count,BorderLayout.WEST);
        bottom.add(row(button("View details",this::details),delete),BorderLayout.EAST);
        body.add(bottom,BorderLayout.SOUTH);
        for (JComboBox<?> combo : List.of(status,category,priority,group)) combo.addActionListener(e->filter());
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){filter();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){filter();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){filter();}
        });
        JButton logout = button("Sign out",()->login(""));
        if (admin) display(body,label("Administrator",15,true),button("Statistics",this::statistics),logout);
        else display(body,button("My profile",()->info("My profile",profile(system.getStudent(user)))),
                button("Notifications",this::notifications),button("Help",this::help),logout);
        refresh();
    }

    private void refresh() {
        system.loadData();
        List<Complaint> all = admin ? system.getAllComplaints() : system.getComplaintsByStudent(user);
        int done=0, active=0;
        for (Complaint c:all) {
            switch (c.getStatus()) {
                case "CLOSED","RESOLVED" -> done++;
                case "IN_PROGRESS","UNDER_REVIEW" -> active++;
            }
        }
        totals.setText("  "+(all.size()-active-done)+" awaiting review        "+active+
                " in progress or review        "+done+" resolved or closed");
        filter();
    }

    private boolean matches(JComboBox<String> combo,String value) {
        return combo.getSelectedIndex()==0 || human(value).equals(combo.getSelectedItem());
    }

    private String groupName(Complaint c) {
        String date = DATE.format(c.getSubmissionDate());
        return switch(group.getSelectedIndex()) {
            case 1 -> date.substring(0,10);
            case 2 -> date.substring(0,7);
            case 3 -> date.substring(0,4);
            case 4 -> human(c.getCategory());
            case 5 -> human(c.getStatus());
            case 6 -> human(c.getPriorityString());
            default -> "";
        };
    }

    private void filter() {
        String q = search.getText().strip().toLowerCase(Locale.ROOT);
        visible.clear();
        List<Complaint> all = admin ? system.getAllComplaints() : system.getComplaintsByStudent(user);
        for (Complaint c:all) {
            Student s = system.getStudent(c.getStudentId());
            String text = String.join(" ",c.getComplaintId(),c.getStudentId(),s==null?"":s.getName(),
                    c.getTitle(),c.getDescription(),c.getAssignedDepartment(),Objects.toString(c.getFeedback(),""));
            if (text.toLowerCase(Locale.ROOT).contains(q) && matches(status,c.getStatus()) &&
                    matches(category,c.getCategory()) && matches(priority,c.getPriorityString())) visible.add(c);
        }
        visible.sort(Comparator.comparing(this::groupName)
                .thenComparing(Complaint::getSubmissionDate,Comparator.reverseOrder()));
        DefaultTableModel model = new DefaultTableModel(new String[]{"Case","Title","Category","Priority",
                "Status","Submitted",admin?"Student":"Assigned to"},0) {
            public boolean isCellEditable(int row,int col) {return false;}
        };
        if (group.getSelectedIndex()>0) model.addColumn("Group");
        for (Complaint c:visible) {
            Student student = system.getStudent(c.getStudentId());
            model.addRow(new Object[]{c.getComplaintId(),c.getTitle(),human(c.getCategory()),
                    human(c.getPriorityString()),human(c.getStatus()),DATE.format(c.getSubmissionDate()),
                    admin ? (student==null?c.getStudentId():student.getName()) : human(c.getAssignedDepartment()),groupName(c)});
        }
        table.setModel(model);
        int[] widths = {72,240,148,88,132,156,160,120};
        for (int i=0;i<model.getColumnCount();i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        count.setText(all.isEmpty()?"No complaints yet":visible.size()+" of "+all.size()+" complaints");
    }

    private Complaint selected() {
        int row = table.getSelectedRow();
        if (row<0) {error("Select a complaint first.");return null;}
        String id = visible.get(row).getComplaintId();
        system.loadData();
        Complaint c = system.getComplaint(id);
        if (c==null || (!admin && !user.equals(c.getStudentId()))) {
            refresh();
            error("This complaint is no longer available.");
            return null;
        }
        return c;
    }

    private static String profile(Student s) {
        return s==null ? "" : s.getName()+" · "+s.getStudentId()+"\n"+s.getDepartment()+"\n"+s.getEmail()+" · "+s.getContactNumber();
    }

    private void details() {
        Complaint c = selected();
        if (c==null) return;
        info(c.getComplaintId()+" · "+human(c.getStatus()),c.getTitle()+"\n\n"+c.getDescription()+
                "\n\n"+human(c.getCategory())+" · "+human(c.getPriorityString())+" priority"+
                "\nAssigned to "+human(c.getAssignedDepartment())+"\nSubmitted "+DATE.format(c.getSubmissionDate())+
                (c.getResolutionDate()==null?"":"\nResolved "+DATE.format(c.getResolutionDate()))+
                "\n\nDepartment response\n"+Objects.toString(c.getFeedback(),"No response yet")+
                (admin?"\n\n"+profile(system.getStudent(c.getStudentId())):""));
    }

    private void update() {
        Complaint c = selected();
        if (c==null || !admin) return;
        JComboBox<String> state = choices(null,GrievanceRedressalSystem.STATUSES);
        state.setSelectedItem(human(c.getStatus()));
        JTextArea feedback = area(c.getFeedback(),6);
        if (confirm("Update "+c.getComplaintId(),form("Status",state,"Response to student",new JScrollPane(feedback)),"Save changes")) {
            try {
                system.updateStatus(c.getComplaintId(),GrievanceRedressalSystem.STATUSES[state.getSelectedIndex()],feedback.getText());
            } catch (RuntimeException e) {error(e.getMessage());}
            refresh();
        }
    }

    private void delete() {
        Complaint c = selected();
        if (c==null) return;
        if (JOptionPane.showConfirmDialog(this,"Permanently delete "+c.getComplaintId()+"?\n"+c.getTitle(),
                "Delete complaint",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION) {
            try {system.deleteComplaint(c.getComplaintId());}
            catch (GrievanceException e) {error(e.getMessage());}
            refresh();
        }
    }

    private void submit() {
        JTextField title = input(false);
        JTextArea description = area("",6);
        JComboBox<String> type = choices(null,GrievanceRedressalSystem.CATEGORIES);
        JComboBox<String> level = new JComboBox<>();
        Runnable setLevel = () -> {
            int max = Complaint.determinePriority(GrievanceRedressalSystem.CATEGORIES[type.getSelectedIndex()]);
            level.setModel(new DefaultComboBoxModel<>(Arrays.copyOf(new String[]{"High","Medium","Low"},max)));
            level.setSelectedIndex(max-1);
        };
        type.addActionListener(e->setLevel.run());
        setLevel.run();
        JPanel fields = form("Title",title,"Category",type,"Priority · based on category",level,
                "Description",new JScrollPane(description));
        while (confirm("New complaint",fields,"Submit complaint")) {
            try {
                String ref = system.submitComplaint(user,title.getText().strip(),description.getText().strip(),
                        GrievanceRedressalSystem.CATEGORIES[type.getSelectedIndex()],level.getSelectedIndex()+1);
                dashboard();
                count.setText("Complaint "+ref+" submitted");
                return;
            } catch (GrievanceException e) {error(e.getMessage());}
        }
    }

    private void notifications() {
        system.loadData();
        List<String> items = system.getNotifications(user);
        info("Notifications",items.isEmpty()?"No notifications yet":String.join("\n\n",items));
    }

    private void help() {
        info("Help","Choose New complaint and describe the issue. Your category determines the department and minimum priority."+
                "\n\nSelect a complaint and choose View details to see the response. Double-clicking also opens the details."+
                "\n\nRefresh to check for changes. Notifications lists updates to your complaints. Export CSV saves the filtered list.");
    }

    private void statistics() {
        refresh();
        StringBuilder text = new StringBuilder("Total complaints     "+system.getAllComplaints().size()+"\n");
        Map<String,Long> stats = system.getStatusStats();
        for (String key:GrievanceRedressalSystem.STATUSES)
            text.append("\n").append(human(key)).append("     ").append(stats.getOrDefault(key,0L));
        info("Complaint statistics",text.toString());
    }

    static String csv(String... values) {
        StringJoiner line = new StringJoiner(",");
        for (String value:values) {
            String text = Objects.toString(value,"");
            if (!text.isEmpty() && "=+-@\t\r".indexOf(text.charAt(0))>=0) text="'"+text;
            line.add("\""+text.replace("\"","\"\"")+"\"");
        }
        return line.toString();
    }

    private void export() {
        if (visible.isEmpty()) {error("No complaints to export.");return;}
        JFileChooser picker = new JFileChooser();
        picker.setSelectedFile(new File("complaints-"+java.time.LocalDate.now()+".csv"));
        if (picker.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        File file = picker.getSelectedFile();
        if (file.exists() && JOptionPane.showConfirmDialog(this,"Replace the existing file?",
                "Export complaints",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        try (Writer out = java.nio.file.Files.newBufferedWriter(file.toPath())) {
            out.write("\uFEFFid,studentId,studentName,title,description,category,priority,status,assignedDepartment,date,resolved,feedback\r\n");
            for (Complaint c:visible) {
                Student student = system.getStudent(c.getStudentId());
                out.write(csv(c.getComplaintId(),c.getStudentId(),student==null?"":student.getName(),
                        c.getTitle(),c.getDescription(),c.getCategory(),c.getPriorityString(),c.getStatus(),
                        c.getAssignedDepartment(),DATE.format(c.getSubmissionDate()),
                        c.getResolutionDate()==null?"":DATE.format(c.getResolutionDate()),c.getFeedback())+"\r\n");
            }
        } catch (IOException e) {error(e.getMessage());return;}
        JOptionPane.showMessageDialog(this,"Saved "+visible.size()+" complaints to "+file.getName());
    }

    static void theme() {
        for (String key:List.of("Label","Button","ComboBox","TextField","PasswordField","TextArea","Table","OptionPane.message"))
            UIManager.put(key+".font",font(15,false));
        UIManager.put("Panel.background",Color.WHITE);
        UIManager.put("OptionPane.background",Color.WHITE);
        UIManager.put("ComboBox.background",Color.WHITE);
        UIManager.put("ComboBox.selectionBackground",GREEN);
        UIManager.put("ComboBox.selectionForeground",Color.WHITE);
        UIManager.put("Button.background",Color.WHITE);
        UIManager.put("Button.select",new Color(0xDDE8D6));
        UIManager.put("TableHeader.background",PAPER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            theme();
            new GrievanceRedressalApp().setVisible(true);
        });
    }
}
