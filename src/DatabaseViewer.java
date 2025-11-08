import java.sql.*;

/**
 * Simple utility to view the contents of the complaints database
 */
public class DatabaseViewer {
    private static final String DB_URL = "jdbc:sqlite:grievance.db";
    
    public static void main(String[] args) {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection(DB_URL);
            
            System.out.println("=".repeat(80));
            System.out.println("COMPLAINT DATABASE VIEWER");
            System.out.println("=".repeat(80));
            
            // View Students
            System.out.println("\n📚 STUDENTS:");
            System.out.println("-".repeat(80));
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT student_id, name, email, department FROM students");
            
            System.out.printf("%-10s %-25s %-30s %-20s%n", "ID", "Name", "Email", "Department");
            System.out.println("-".repeat(80));
            
            while (rs.next()) {
                System.out.printf("%-10s %-25s %-30s %-20s%n",
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("department")
                );
            }
            rs.close();
            
            // View Complaints
            System.out.println("\n📋 COMPLAINTS:");
            System.out.println("-".repeat(80));
            rs = stmt.executeQuery("SELECT complaint_id, student_id, title, category, status, priority FROM complaints");
            
            System.out.printf("%-10s %-10s %-30s %-15s %-12s %-8s%n", 
                "ID", "Student", "Title", "Category", "Status", "Priority");
            System.out.println("-".repeat(80));
            
            while (rs.next()) {
                System.out.printf("%-10s %-10s %-30s %-15s %-12s %-8s%n",
                    rs.getString("complaint_id"),
                    rs.getString("student_id"),
                    truncate(rs.getString("title"), 28),
                    rs.getString("category"),
                    rs.getString("status"),
                    rs.getInt("priority")
                );
            }
            rs.close();
            
            // View Statistics
            System.out.println("\n📊 STATISTICS:");
            System.out.println("-".repeat(80));
            
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM students");
            if (rs.next()) {
                System.out.println("Total Students: " + rs.getInt("count"));
            }
            rs.close();
            
            rs = stmt.executeQuery("SELECT COUNT(*) as count FROM complaints");
            if (rs.next()) {
                System.out.println("Total Complaints: " + rs.getInt("count"));
            }
            rs.close();
            
            rs = stmt.executeQuery("SELECT status, COUNT(*) as count FROM complaints GROUP BY status");
            System.out.println("\nComplaints by Status:");
            while (rs.next()) {
                System.out.println("  " + rs.getString("status") + ": " + rs.getInt("count"));
            }
            rs.close();
            
            stmt.close();
            conn.close();
            
            System.out.println("\n" + "=".repeat(80));
            
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found!");
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
    
    private static String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
}
