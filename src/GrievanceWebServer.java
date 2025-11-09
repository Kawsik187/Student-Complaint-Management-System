import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Embedded Web Server for Complaint Management System
 * Runs alongside the desktop app on localhost
 * Students can access via browser: http://localhost:8080
 */
public class GrievanceWebServer {
    private static final int PORT = 8080;
    private static HttpServer server;
    private static GrievanceRedressalSystem system;

    public static void main(String[] args) {
        try {
            system = new GrievanceRedressalSystem();
            startWebServer();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void startWebServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        // Routes
        server.createContext("/", new HomeHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/register", new RegisterHandler());
        server.createContext("/student-dashboard", new StudentDashboardHandler());
        server.createContext("/admin-dashboard", new AdminDashboardHandler());
        server.createContext("/submit-complaint", new SubmitComplaintHandler());
        server.createContext("/api/debug-students", new APIDebugStudentsHandler());
        server.createContext("/api/login", new APILoginHandler());
        server.createContext("/api/register", new APIRegisterHandler());
        server.createContext("/api/submit-complaint", new APISubmitComplaintHandler());
        server.createContext("/api/my-complaints", new APIMyComplaintsHandler());
        server.createContext("/api/all-complaints", new APIAllComplaintsHandler());
    server.createContext("/api/all-complaints-csv", new APIAllComplaintsCSVHandler());
        server.createContext("/api/all-students", new APIAllStudentsHandler());
        server.createContext("/api/update-status", new APIUpdateStatusHandler());
        server.createContext("/api/delete-complaint", new APIDeleteComplaintHandler());
        server.createContext("/api/logout", new APILogoutHandler());
        server.createContext("/static", new StaticFileHandler());
        
        server.setExecutor(null);
        server.start();
        
        System.out.println("╔════════════════════════════════════════════════════════╗");
    System.out.println("║  Complaint Management Web Server Started Successfully! ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("🌐 Web Access: http://localhost:" + PORT);
        System.out.println("📱 Mobile Access: http://[YOUR-IP]:" + PORT);
        System.out.println();
    System.out.println("Students can now access the Complaint Management System from:");
        System.out.println("  • Web browsers (Chrome, Firefox, Safari)");
        System.out.println("  • Mobile phones (on same network)");
        System.out.println("  • Tablets and other devices");
        System.out.println();
        System.out.println("Press Ctrl+C to stop the server");
        System.out.println("════════════════════════════════════════════════════════");
    }

    public static void stopWebServer() {
        if (server != null) {
            server.stop(0);
            System.out.println("Web server stopped.");
        }
    }

    // Session management
    private static Map<String, String> sessions = new HashMap<>();
    // Simple admin API token for desktop admin client (CHANGE this value before exposing to internet)
    private static final String ADMIN_API_TOKEN = "local-admin-secret-please-change";

    // Home Page Handler
    static class HomeHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String response = getHomePage();
            sendResponse(exchange, 200, response);
        }
    }

    // Login Page Handler
    static class LoginHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String response = getLoginPage();
            sendResponse(exchange, 200, response);
        }
    }

    // Register Page Handler
    static class RegisterHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String response = getRegisterPage();
            sendResponse(exchange, 200, response);
        }
    }

    // Student Dashboard Handler
    static class StudentDashboardHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String sessionId = getSessionId(exchange);
            String studentId = sessions.get(sessionId);
            
            System.out.println("Dashboard access - SessionId: " + sessionId);
            System.out.println("Dashboard access - StudentId: " + studentId);
            
            if (studentId == null) {
                System.out.println("No valid session, redirecting to login");
                exchange.getResponseHeaders().add("Location", "/login");
                sendResponse(exchange, 302, "");
                return;
            }
            
            System.out.println("Loading dashboard for: " + studentId);
            String response = getStudentDashboardPage(studentId);
            sendResponse(exchange, 200, response);
        }
    }

    // Admin Dashboard Handler
    static class AdminDashboardHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String sessionId = getSessionId(exchange);
            String userId = sessions.get(sessionId);
            
            if (userId == null || !userId.equals("ADMIN")) {
                exchange.getResponseHeaders().add("Location", "/login");
                sendResponse(exchange, 302, "");
                return;
            }
            
            String response = getAdminDashboardPage();
            sendResponse(exchange, 200, response);
        }
    }

    // Submit Complaint Page Handler
    static class SubmitComplaintHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String sessionId = getSessionId(exchange);
            String studentId = sessions.get(sessionId);
            
            if (studentId == null) {
                exchange.getResponseHeaders().add("Location", "/login");
                sendResponse(exchange, 302, "");
                return;
            }
            
            String response = getSubmitComplaintPage(studentId);
            sendResponse(exchange, 200, response);
        }
    }

    // API: Login Handler
    static class APILoginHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = getRequestBody(exchange);
                Map<String, String> params = parseFormData(body);
                
                String studentId = params.get("studentId");
                String password = params.get("password");
                
                // Convert student ID to proper format (same as desktop app)
                if (studentId != null) {
                    studentId = studentId.trim();
                    // Desktop app uses exact ID as entered, no automatic conversions
                }
                
                System.out.println("Login attempt - Student ID: " + studentId);
                
                // Check for empty fields
                if (studentId == null || studentId.isEmpty() || password == null || password.isEmpty()) {
                    System.out.println("Login failed - Empty fields");
                    exchange.getResponseHeaders().add("Location", "/login?error=empty");
                    sendResponse(exchange, 302, "");
                    return;
                }
                
                try {
                    // Check if admin (same as desktop app)
                    if (studentId.equals("ADMIN")) {
                        if (system.authenticateAdmin(password)) {
                            String sessionId = UUID.randomUUID().toString();
                            sessions.put(sessionId, "ADMIN");
                            
                            System.out.println("Admin login successful");
                            exchange.getResponseHeaders().add("Set-Cookie", "sessionId=" + sessionId + "; Path=/; HttpOnly");
                            exchange.getResponseHeaders().add("Location", "/admin-dashboard");
                            sendResponse(exchange, 302, "");
                        } else {
                            System.out.println("Invalid admin password");
                            exchange.getResponseHeaders().add("Location", "/login?error=adminpass");
                            sendResponse(exchange, 302, "");
                        }
                    } 
                    // Check if student exists (same as desktop app)
                    else if (system.studentExists(studentId)) {
                        if (system.authenticateStudent(studentId, password)) {
                            String sessionId = UUID.randomUUID().toString();
                            sessions.put(sessionId, studentId);
                            
                            System.out.println("Student login successful: " + studentId);
                            System.out.println("Session created: " + sessionId);
                            exchange.getResponseHeaders().add("Set-Cookie", "sessionId=" + sessionId + "; Path=/; HttpOnly");
                            exchange.getResponseHeaders().add("Location", "/student-dashboard");
                            sendResponse(exchange, 302, "");
                        } else {
                            System.out.println("Invalid password for: " + studentId);
                            exchange.getResponseHeaders().add("Location", "/login?error=password");
                            sendResponse(exchange, 302, "");
                        }
                    } 
                    // Student ID not found (same as desktop app)
                    else {
                        System.out.println("Student ID not found: " + studentId);
                        exchange.getResponseHeaders().add("Location", "/login?error=notfound");
                        sendResponse(exchange, 302, "");
                    }
                } catch (Exception e) {
                    System.out.println("Login error: " + e.getMessage());
                    e.printStackTrace();
                    exchange.getResponseHeaders().add("Location", "/login?error=system");
                    sendResponse(exchange, 302, "");
                }
            }
        }
    }

    // API: Register Handler
    static class APIRegisterHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = getRequestBody(exchange);
                Map<String, String> params = parseFormData(body);
                
                try {
                    system.registerStudent(
                        params.get("studentId"),
                        params.get("name"),
                        params.get("email"),
                        params.get("department"),
                        params.get("contactNumber"),
                        params.get("password")
                    );
                    
                    exchange.getResponseHeaders().add("Location", "/login?registered=1");
                    sendResponse(exchange, 302, "");
                } catch (Exception e) {
                    exchange.getResponseHeaders().add("Location", "/register?error=1");
                    sendResponse(exchange, 302, "");
                }
            }
        }
    }

    // API: Submit Complaint Handler
    static class APISubmitComplaintHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String sessionId = getSessionId(exchange);
                String studentId = sessions.get(sessionId);
                
                if (studentId == null) {
                    exchange.getResponseHeaders().add("Location", "/login");
                    sendResponse(exchange, 302, "");
                    return;
                }
                
                String body = getRequestBody(exchange);
                Map<String, String> params = parseFormData(body);
                
                try {
                    // submitComplaint only takes 4 parameters (no priority in method signature)
                    system.submitComplaint(
                        studentId,
                        params.get("title"),
                        params.get("description"),
                        params.get("category")
                    );
                    
                    exchange.getResponseHeaders().add("Location", "/student-dashboard?submitted=1");
                    sendResponse(exchange, 302, "");
                } catch (Exception e) {
                    exchange.getResponseHeaders().add("Location", "/submit-complaint?error=1");
                    sendResponse(exchange, 302, "");
                }
            }
        }
    }

    // API: Get My Complaints (JSON)
    static class APIMyComplaintsHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String sessionId = getSessionId(exchange);
            String studentId = sessions.get(sessionId);
            
            if (studentId == null) {
                sendJSONResponse(exchange, 401, "{\"error\": \"Unauthorized\"}");
                return;
            }
            
            try {
                // Use getComplaintsByStudent instead of getStudentComplaints
                List<Complaint> complaints = system.getComplaintsByStudent(studentId);
                String json = complaintsToJSON(complaints);
                sendJSONResponse(exchange, 200, json);
            } catch (Exception e) {
                sendJSONResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
            }
        }
    }

    // API: Get All Complaints (Admin only)
    static class APIAllComplaintsHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String sessionId = getSessionId(exchange);
            String userId = sessions.get(sessionId);
            
            String token = exchange.getRequestHeaders().getFirst("X-Admin-Token");
            if ((userId == null || !userId.equals("ADMIN")) && (token == null || !token.equals(ADMIN_API_TOKEN))) {
                sendJSONResponse(exchange, 401, "{\"error\": \"Unauthorized\"}");
                return;
            }
            
            try {
                List<Complaint> complaints = system.getAllComplaints();
                String json = complaintsToJSON(complaints);
                sendJSONResponse(exchange, 200, json);
            } catch (Exception e) {
                sendJSONResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
            }
        }
    }

    // API: Get All Students (Admin only)
    static class APIAllStudentsHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String sessionId = getSessionId(exchange);
            String userId = sessions.get(sessionId);
            String token = exchange.getRequestHeaders().getFirst("X-Admin-Token");

            if (userId == null || !userId.equals("ADMIN")) {
                if (token == null || !token.equals(ADMIN_API_TOKEN)) {
                    sendJSONResponse(exchange, 401, "{\"error\": \"Unauthorized\"}");
                    return;
                }
            }

            try {
                List<Student> studentsList = system.getAllStudents();
                String json = studentsToJSON(studentsList);
                sendJSONResponse(exchange, 200, json);
            } catch (Exception e) {
                sendJSONResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
            }
        }
    }

    // API: Update Status (Admin only)
    static class APIUpdateStatusHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String sessionId = getSessionId(exchange);
                String userId = sessions.get(sessionId);
                
                String token = exchange.getRequestHeaders().getFirst("X-Admin-Token");
                if ((userId == null || !userId.equals("ADMIN")) && (token == null || !token.equals(ADMIN_API_TOKEN))) {
                    sendJSONResponse(exchange, 401, "{\"error\": \"Unauthorized\"}");
                    return;
                }
                
                String body = getRequestBody(exchange);
                Map<String, String> params = parseFormData(body);
                
                try {
                    system.updateStatus(
                        params.get("complaintId"),
                        params.get("status"),
                        params.get("feedback")
                    );
                    sendJSONResponse(exchange, 200, "{\"success\": true}");
                } catch (Exception e) {
                    sendJSONResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
                }
            }
        }
    }

    // API: Delete Complaint (Admin only)
    static class APIDeleteComplaintHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String sessionId = getSessionId(exchange);
                String userId = sessions.get(sessionId);
                
                String token = exchange.getRequestHeaders().getFirst("X-Admin-Token");
                if ((userId == null || !userId.equals("ADMIN")) && (token == null || !token.equals(ADMIN_API_TOKEN))) {
                    sendJSONResponse(exchange, 401, "{\"error\": \"Unauthorized\"}");
                    return;
                }
                
                String body = getRequestBody(exchange);
                Map<String, String> params = parseFormData(body);
                
                try {
                    system.deleteComplaint(params.get("complaintId"));
                    sendJSONResponse(exchange, 200, "{\"success\": true}");
                } catch (Exception e) {
                    sendJSONResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
                }
            }
        }
    }

    // API: Logout Handler
    static class APILogoutHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String sessionId = getSessionId(exchange);
            sessions.remove(sessionId);
            
            exchange.getResponseHeaders().add("Set-Cookie", "sessionId=; Max-Age=0");
            exchange.getResponseHeaders().add("Location", "/login");
            sendResponse(exchange, 302, "");
        }
    }

    // API: Debug Students Handler (to check what's in the database)
    static class APIDebugStudentsHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            StringBuilder json = new StringBuilder();
            json.append("[");
            
            boolean first = true;
            for (Student student : system.getAllStudents()) {
                if (!first) json.append(",");
                json.append("{")
                    .append("\"studentId\":\"").append(student.getStudentId()).append("\",")
                    .append("\"name\":\"").append(student.getName()).append("\",")
                    .append("\"email\":\"").append(student.getEmail()).append("\",")
                    .append("\"department\":\"").append(student.getDepartment()).append("\",")
                    .append("\"contact\":\"").append(student.getContactNumber()).append("\"")
                    .append("}");
                first = false;
            }
            json.append("]");
            
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            sendResponse(exchange, 200, json.toString());
        }
    }

    // Static File Handler (for CSS/JS)
    static class StaticFileHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            
            if (path.endsWith(".css")) {
                exchange.getResponseHeaders().add("Content-Type", "text/css");
                sendResponse(exchange, 200, getCSS());
            } else if (path.endsWith(".js")) {
                exchange.getResponseHeaders().add("Content-Type", "application/javascript");
                sendResponse(exchange, 200, getJavaScript());
            } else {
                sendResponse(exchange, 404, "Not Found");
            }
        }
    }

    // Utility Methods
    private static String getSessionId(HttpExchange exchange) {
        String cookie = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookie != null && cookie.contains("sessionId=")) {
            return cookie.split("sessionId=")[1].split(";")[0];
        }
        return null;
    }

    private static String getRequestBody(HttpExchange exchange) throws IOException {
        InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
        BufferedReader br = new BufferedReader(isr);
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }

    private static Map<String, String> parseFormData(String formData) {
        Map<String, String> params = new HashMap<>();
        String[] pairs = formData.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2) {
                params.put(
                    java.net.URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8),
                    java.net.URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8)
                );
            }
        }
        return params;
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static void sendJSONResponse(HttpExchange exchange, int statusCode, String json) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        sendResponse(exchange, statusCode, json);
    }

    private static String complaintsToJSON(List<Complaint> complaints) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < complaints.size(); i++) {
            Complaint c = complaints.get(i);
            json.append("{");
            json.append("\"id\":\"").append(c.getComplaintId()).append("\",");
            json.append("\"studentId\":\"").append(c.getStudentId()).append("\",");
            // Include student details when available so clients can show Name/Dept/Email/Contact
            try {
                Student s = system.getStudent(c.getStudentId());
                if (s != null) {
                    json.append("\"studentName\":\"").append(escapeJSON(s.getName())).append("\",");
                    json.append("\"studentEmail\":\"").append(escapeJSON(s.getEmail())).append("\",");
                    json.append("\"studentDepartment\":\"").append(escapeJSON(s.getDepartment())).append("\",");
                    json.append("\"studentContact\":\"").append(escapeJSON(s.getContactNumber())).append("\",");
                } else {
                    json.append("\"studentName\":\"\",");
                    json.append("\"studentEmail\":\"\",");
                    json.append("\"studentDepartment\":\"\",");
                    json.append("\"studentContact\":\"\",");
                }
            } catch (Exception ex) {
                json.append("\"studentName\":\"\",");
                json.append("\"studentEmail\":\"\",");
                json.append("\"studentDepartment\":\"\",");
                json.append("\"studentContact\":\"\",");
            }
            json.append("\"title\":\"").append(escapeJSON(c.getTitle())).append("\",");
            json.append("\"description\":\"").append(escapeJSON(c.getDescription())).append("\",");
            json.append("\"category\":\"").append(c.getCategory()).append("\",");
            json.append("\"status\":\"").append(c.getStatus()).append("\",");
            json.append("\"priority\":\"").append(c.getPriorityString()).append("\",");
            // Format date for client display (no 'T' or nanos)
            DateTimeFormatter jsFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            json.append("\"date\":\"").append(c.getSubmissionDate().format(jsFmt)).append("\"");
            json.append("}");
            if (i < complaints.size() - 1) json.append(",");
        }
        json.append("]");
        return json.toString();
    }

    private static String studentsToJSON(List<Student> students) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            json.append("{");
            json.append("\"studentId\":\"").append(s.getStudentId()).append("\",");
            json.append("\"name\":\"").append(escapeJSON(s.getName())).append("\",");
            json.append("\"email\":\"").append(escapeJSON(s.getEmail())).append("\",");
            json.append("\"department\":\"").append(escapeJSON(s.getDepartment())).append("\",");
            json.append("\"contactNumber\":\"").append(escapeJSON(s.getContactNumber())).append("\"");
            json.append("}");
            if (i < students.size() - 1) json.append(",");
        }
        json.append("]");
        return json.toString();
    }

    // Simple TSV/CSV output for admin clients (easier parsing by desktop client)
    private static String complaintsToTSV(List<Complaint> complaints) {
        StringBuilder sb = new StringBuilder();
        // Header (added resolution_date so clients can show resolved timestamps)
        sb.append("id\tstudentId\ttitle\tdescription\tcategory\tstatus\tpriority\tdate\tresolution_date\tassignedDepartment\n");
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Complaint c : complaints) {
            sb.append(escapeTSV(c.getComplaintId())).append('\t')
              .append(escapeTSV(c.getStudentId())).append('\t')
              .append(escapeTSV(c.getTitle())).append('\t')
              .append(escapeTSV(c.getDescription())).append('\t')
              .append(escapeTSV(c.getCategory())).append('\t')
              .append(escapeTSV(c.getStatus())).append('\t')
              .append(escapeTSV(c.getPriorityString())).append('\t')
              .append(escapeTSV(c.getSubmissionDate().format(fmt))).append('\t')
              .append(escapeTSV(c.getResolutionDate() != null ? c.getResolutionDate().format(fmt) : "")).append('\t')
              .append(escapeTSV(c.getAssignedDepartment())).append('\n');
        }
        return sb.toString();
    }

    private static String escapeTSV(String s) {
        if (s == null) return "";
        return s.replace("\t", " ").replace("\n", " ").replace("\r", " ");
    }

    // API: Get All Complaints as TSV (Admin only or by admin token)
    static class APIAllComplaintsCSVHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String sessionId = getSessionId(exchange);
            String userId = sessions.get(sessionId);
            String token = exchange.getRequestHeaders().getFirst("X-Admin-Token");

            if (userId == null || !userId.equals("ADMIN")) {
                if (token == null || !token.equals(ADMIN_API_TOKEN)) {
                    sendJSONResponse(exchange, 401, "{\"error\": \"Unauthorized\"}");
                    return;
                }
            }

            try {
                List<Complaint> complaints = system.getAllComplaints();
                String tsv = complaintsToTSV(complaints);
                exchange.getResponseHeaders().add("Content-Type", "text/tab-separated-values; charset=utf-8");
                sendResponse(exchange, 200, tsv);
            } catch (Exception e) {
                sendJSONResponse(exchange, 500, "{\"error\": \"" + e.getMessage() + "\"}");
            }
        }
    }

    private static String escapeJSON(String str) {
        return str.replace("\"", "\\\"").replace("\n", "\\n");
    }

    // HTML Pages
    private static String getHomePage() {
    return "<!DOCTYPE html><html><head><title>Complaint Management System for Students</title>" +
            "<link rel='stylesheet' href='/static/style.css'></head><body>" +
            getHeader() +
            "<div class='container'>" +
            "<div class='hero'>" +
            "<h1>Complaint Management System for Students</h1>" +
            "<p>Submit and track your complaints online</p>" +
            "<div class='buttons'>" +
            "<a href='/login' class='btn btn-primary'>Student Login</a>" +
            "<a href='/register' class='btn btn-secondary'>Register</a>" +
            "</div></div>" +
            "<div class='features'>" +
            "<div class='feature'><h3>Submit Complaints</h3><p>Easily submit your complaints online</p></div>" +
            "<div class='feature'><h3>Track Status</h3><p>Monitor your complaint progress</p></div>" +
            "<div class='feature'><h3>Get Notifications</h3><p>Receive updates on your complaints</p></div>" +
            "</div></div>" +
            getFooter() +
            "</body></html>";
    }

    private static String getLoginPage() {
        String error = "";
    return "<!DOCTYPE html><html><head><title>Login - Complaint Management System for Students</title>" +
            "<link rel='stylesheet' href='/static/style.css'></head><body>" +
            getHeader() +
            "<div class='container'>" +
            "<div class='form-container'>" +
            "<h2>Student Login</h2>" +
            "<div style='color: red; margin-bottom: 15px; padding: 10px; background: #ffebee; border-radius: 5px; display: none;' id='error-msg'></div>" +
            "<form method='POST' action='/api/login'>" +
            "<div class='form-group'>" +
            "<label>User ID</label>" +
            "<input type='text' name='studentId' required placeholder='Enter your User ID'>" +
            "</div>" +
            "<div class='form-group'>" +
            "<label>Password</label>" +
            "<input type='password' name='password' required placeholder='Enter your password'>" +
            "</div>" +
            "<div style='display:flex; gap:12px; margin-top:10px;'>" +
            "<button type='submit' class='btn btn-primary'>Login</button>" +
            "<a href='/register' class='btn btn-secondary' style='display:inline-block; padding:12px 20px; text-align:center;'>Register</a>" +
            "</div>" +
            "</form>" +
            "</div></div>" +
            getFooter() +
            "<script>" +
            "const params = new URLSearchParams(window.location.search);" +
            "const error = params.get('error');" +
            "const errorMsg = document.getElementById('error-msg');" +
            "if (error === 'empty') {" +
            "  errorMsg.textContent = 'Please enter User ID and Password';" +
            "  errorMsg.style.display = 'block';" +
            "} else if (error === 'adminpass') {" +
            "  errorMsg.textContent = 'Invalid admin password!';" +
            "  errorMsg.style.display = 'block';" +
            "} else if (error === 'password') {" +
            "  errorMsg.textContent = 'Invalid password!';" +
            "  errorMsg.style.display = 'block';" +
            "} else if (error === 'notfound') {" +
            "  errorMsg.textContent = 'User ID not found. Please register first.';" +
            "  errorMsg.style.display = 'block';" +
            "} else if (error === 'system') {" +
            "  errorMsg.textContent = 'System error. Please try again.';" +
            "  errorMsg.style.display = 'block';" +
            "}" +
            "</script>" +
            "</body></html>";
    }

    private static String getRegisterPage() {
    return "<!DOCTYPE html><html><head><title>Register - Complaint Management System for Students</title>" +
            "<link rel='stylesheet' href='/static/style.css'></head><body>" +
            getHeader() +
            "<div class='container'>" +
            "<div class='form-container'>" +
            "<h2>Student Registration</h2>" +
            "<form method='POST' action='/api/register'>" +
            "<div class='form-group'>" +
            "<label>Student ID</label>" +
            "<input type='text' name='studentId' required placeholder='e.g., S001'>" +
            "</div>" +
            "<div class='form-group'>" +
            "<label>Full Name</label>" +
            "<input type='text' name='name' required placeholder='Enter your full name'>" +
            "</div>" +
            "<div class='form-group'>" +
            "<label>Email</label>" +
            "<input type='email' name='email' required placeholder='your.email@university.edu'>" +
            "</div>" +
            "<div class='form-group'>" +
            "<label>Department</label>" +
            "<select name='department' required>" +
            "<option value=''>Select Department</option>" +
            "<option value='Computer Science and Engineering (CSE)'>Computer Science and Engineering (CSE)</option>" +
            "<option value='Information Technology (IT)'>Information Technology (IT)</option>" +
            "<option value='Artificial Intelligence and Data Science (AI&DS)'>Artificial Intelligence and Data Science (AI&DS)</option>" +
            "<option value='Computer Science and Business Systems (CSBS)'>Computer Science and Business Systems (CSBS)</option>" +
            "<option value='Electronics and Communication Engineering (ECE)'>Electronics and Communication Engineering (ECE)</option>" +
            "<option value='Electrical and Electronics Engineering (EEE)'>Electrical and Electronics Engineering (EEE)</option>" +
            "<option value='Mechanical Engineering (MECH)'>Mechanical Engineering (MECH)</option>" +
            "<option value='Civil Engineering (CIVIL)'>Civil Engineering (CIVIL)</option>" +
            "<option value='M.E. Computer Science and Engineering'>M.E. Computer Science and Engineering</option>" +
            "<option value='M.E. Applied Electronics'>M.E. Applied Electronics</option>" +
            "<option value='MBA'>MBA</option>" +
            "</select>" +
            "</div>" +
            "<div class='form-group'>" +
            "<label>Contact Number</label>" +
            "<input type='tel' name='contactNumber' required placeholder='9876543210'>" +
            "</div>" +
            "<div class='form-group'>" +
            "<label>Password</label>" +
            "<input type='password' name='password' required placeholder='Create a password'>" +
            "</div>" +
            "<button type='submit' class='btn btn-primary'>Register</button>" +
            "</form>" +
            "<p class='form-footer'>Already have an account? <a href='/login'>Login here</a></p>" +
            "</div></div>" +
            getFooter() +
            "</body></html>";
    }

    private static String getStudentDashboardPage(String studentId) {
        // Get student details from system
        Student student = system.getStudent(studentId);
        String studentName = student != null ? student.getName() : studentId;
        String studentEmail = student != null ? student.getEmail() : "";
        String studentDept = student != null ? student.getDepartment() : "";
        String studentContact = student != null ? student.getContactNumber() : "";
        
    return "<!DOCTYPE html><html><head><title>Dashboard - Complaint Management System for Students</title>" +
            "<link rel='stylesheet' href='/static/style.css'>" +
            "<script src='/static/script.js'></script></head><body>" +
            getHeader() +
            "<div class='container'>" +
            "<div class='dashboard'>" +
            "<div class='student-profile'>" +
            "<h2>👤 Student Profile</h2>" +
            "<div class='profile-info'>" +
            "<p><strong>Student ID:</strong> " + studentId + "</p>" +
            "<p><strong>Name:</strong> " + studentName + "</p>" +
            "<p><strong>Email:</strong> " + studentEmail + "</p>" +
            "<p><strong>Department:</strong> " + studentDept + "</p>" +
            "<p><strong>Contact:</strong> " + studentContact + "</p>" +
            "</div></div>" +
            "<div class='dashboard-header'>" +
            "<h2>Welcome, " + studentName + "!</h2>" +
            "<div class='dashboard-actions'>" +
            "<a href='/submit-complaint' class='btn btn-primary'>Submit New Complaint</a>" +
            "<a href='/api/logout' class='btn btn-secondary'>Logout</a>" +
            "</div></div>" +
            "<div class='complaints-section'>" +
            "<h3>My Complaints</h3>" +
            "<div id='complaints-list'>Loading...</div>" +
            "</div></div></div>" +
            getFooter() +
            "<script>loadComplaints();</script>" +
            "</body></html>";
    }

    private static String getAdminDashboardPage() {
    return "<!DOCTYPE html><html><head><title>Admin Dashboard - Complaint Management System for Students</title>" +
            "<link rel='stylesheet' href='/static/style.css'>" +
            "<script src='/static/script.js'></script></head><body>" +
            getHeader() +
            "<div class='container'>" +
            "<div class='dashboard'>" +
            "<div class='dashboard-header'>" +
            "<h2>Admin Dashboard</h2>" +
            "<div class='dashboard-actions'>" +
            "<button onclick='refreshComplaints()' class='btn btn-primary'>Refresh</button>" +
            "<button onclick='loadUsers()' class='btn btn-info'>View Users</button>" +
            "<a href='/api/logout' class='btn btn-secondary'>Logout</a>" +
            "</div></div>" +
            "<div class='admin-filters'>" +
            "<select id='statusFilter' onchange='filterComplaints()'>" +
            "<option value='ALL'>All Status</option>" +
            "<option value='PENDING'>Pending</option>" +
            "<option value='IN_PROGRESS'>In Progress</option>" +
            "<option value='RESOLVED'>Resolved</option>" +
            "<option value='CLOSED'>Closed</option>" +
            "</select>" +
            "<select id='categoryFilter' onchange='filterComplaints()'>" +
            "<option value='ALL'>All Categories</option>" +
            "<option value='ACADEMIC'>Academic</option>" +
            "<option value='INFRASTRUCTURE'>Infrastructure</option>" +
            "<option value='HOSTEL'>Hostel</option>" +
            "<option value='LIBRARY'>Library</option>" +
            "<option value='TRANSPORT'>Transport</option>" +
            "<option value='CANTEEN'>Canteen</option>" +
            "<option value='SPORTS'>Sports</option>" +
            "<option value='ADMINISTRATIVE'>Administrative</option>" +
            "<option value='FINANCIAL'>Financial</option>" +
            "<option value='OTHER'>Other</option>" +
            "</select>" +
            "</div>" +
            "<div class='complaints-section'>" +
            "<h3>All Complaints</h3>" +
            "<div id='admin-complaints-list'>Loading...</div>" +
            "</div>" +
            "<div class='users-section' style='margin-top:30px;'>" +
            "<h3>Registered Users</h3>" +
            "<div id='users-list'>No data loaded. Click 'View Users' to load.</div>" +
            "</div></div></div>" +
            getFooter() +
            "<script>loadAllComplaints();</script>" +
            "</body></html>";
    }

    private static String getSubmitComplaintPage(String studentId) {
    return "<!DOCTYPE html><html><head><title>Submit Complaint - Complaint Management System for Students</title>" +
            "<link rel='stylesheet' href='/static/style.css'></head><body>" +
            getHeader() +
            "<div class='container'>" +
            "<div class='form-container'>" +
            "<h2>Submit New Complaint</h2>" +
            "<form method='POST' action='/api/submit-complaint'>" +
            "<div class='form-group'>" +
            "<label>Title</label>" +
            "<input type='text' name='title' required placeholder='Brief title of your complaint'>" +
            "</div>" +
            "<div class='form-group'>" +
            "<label>Category</label>" +
            "<select name='category' required>" +
            "<option value='ACADEMIC'>Academic</option>" +
            "<option value='INFRASTRUCTURE'>Infrastructure</option>" +
            "<option value='HOSTEL'>Hostel</option>" +
            "<option value='LIBRARY'>Library</option>" +
            "<option value='TRANSPORT'>Transport</option>" +
            "<option value='CANTEEN'>Canteen</option>" +
            "<option value='SPORTS'>Sports</option>" +
            "<option value='ADMINISTRATIVE'>Administrative</option>" +
            "<option value='FINANCIAL'>Financial</option>" +
            "<option value='OTHER'>Other</option>" +
            "</select>" +
            "</div>" +
            "<div class='form-group'>" +
            "<label>Priority</label>" +
            "<select name='priority' required>" +
            "<option value='1'>Low</option>" +
            "<option value='2'>Medium</option>" +
            "<option value='3'>High</option>" +
            "</select>" +
            "</div>" +
            "<div class='form-group'>" +
            "<label>Description</label>" +
            "<textarea name='description' required rows='6' placeholder='Describe your complaint in detail...'></textarea>" +
            "</div>" +
            "<button type='submit' class='btn btn-primary'>Submit Complaint</button>" +
            "<a href='/student-dashboard' class='btn btn-secondary'>Cancel</a>" +
            "</form>" +
            "</div></div>" +
            getFooter() +
            "</body></html>";
    }

    private static String getHeader() {
        return "<header>" +
            "<div class='header-content'>" +
            "<h1>Complaint Management System for Students</h1>" +
            "<nav><a href='/'>Home</a></nav>" +
            "</div></header>";
    }

    private static String getFooter() {
        return "<footer>" +
            "<p>&copy; 2025 Complaint Management System for Students</p>" +
            "</footer>";
    }

    private static String getCSS() {
        return "* { margin: 0; padding: 0; box-sizing: border-box; }" +
            // Match desktop app background (light gray)
            "body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #ecf0f1; min-height: 100vh; }" +
            // Header uses a gradient similar to the desktop header (dark blue -> primary blue)
            "header { background: linear-gradient(90deg, #34495e 0%, #3498db 100%); padding: 20px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); color: white; }" +
            ".header-content { max-width: 1200px; margin: 0 auto; display: flex; justify-content: space-between; align-items: center; }" +
            "header h1 { color: white; font-size: 24px; }" +
            "nav a { color: white; text-decoration: none; margin-left: 20px; font-weight: 500; }" +
            ".container { max-width: 1200px; margin: 40px auto; padding: 20px; }" +
            ".hero { text-align: center; background: white; padding: 60px 40px; border-radius: 15px; box-shadow: 0 10px 40px rgba(0,0,0,0.1); margin-bottom: 40px; }" +
            ".hero h1 { font-size: 42px; color: #333; margin-bottom: 20px; }" +
            ".hero p { font-size: 18px; color: #666; margin-bottom: 30px; }" +
            ".buttons { display: flex; gap: 20px; justify-content: center; flex-wrap: wrap; }" +
            ".btn { padding: 15px 40px; border-radius: 8px; text-decoration: none; font-weight: 600; transition: all 0.3s; display: inline-block; border: none; cursor: pointer; font-size: 16px; }" +
            ".btn-primary { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; }" +
            ".btn-primary:hover { transform: translateY(-2px); box-shadow: 0 5px 20px rgba(102,126,234,0.4); }" +
            ".btn-secondary { background: white; color: #667eea; border: 2px solid #667eea; }" +
            ".btn-secondary:hover { background: #667eea; color: white; }" +
            ".btn-danger { background: #e74c3c; color: white; padding: 8px 16px; margin: 5px; }" +
            ".btn-success { background: #27ae60; color: white; padding: 8px 16px; margin: 5px; }" +
            ".btn-info { background: #3498db; color: white; padding: 8px 16px; margin: 5px; }" +
            ".features { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 30px; }" +
            ".feature { background: white; padding: 40px; border-radius: 15px; text-align: center; box-shadow: 0 5px 20px rgba(0,0,0,0.1); }" +
            ".feature h3 { font-size: 24px; color: #667eea; margin-bottom: 15px; }" +
            ".feature p { color: #666; line-height: 1.6; }" +
            ".form-container { background: white; padding: 40px; border-radius: 15px; box-shadow: 0 10px 40px rgba(0,0,0,0.1); max-width: 500px; margin: 0 auto; }" +
            ".form-container h2 { color: #333; margin-bottom: 30px; text-align: center; }" +
            ".form-group { margin-bottom: 20px; }" +
            "/* For forms inside the centered form-container align labels and inputs horizontally */" +
            ".form-container .form-group { display: flex; align-items: center; gap: 12px; }" +
            ".form-container .form-group label { width: 140px; margin-bottom: 0; color: #555; font-weight: 500; }" +
            ".form-container .form-group input, .form-container .form-group select, .form-container .form-group textarea { width: auto; flex: 1; padding: 12px; border: 2px solid #e0e0e0; border-radius: 8px; font-size: 14px; transition: border 0.3s; }" +
            ".form-container .form-group input:focus, .form-container .form-group select:focus, .form-container .form-group textarea:focus { outline: none; border-color: #667eea; }" +
            "/* Make the primary action span full width on small screens while keeping side-by-side layout on wider layouts */" +
            ".form-container form > div[style], .form-container form > div.buttons { display: flex; gap: 12px; }" +
            ".form-container .btn { flex: 1; }" +
            ".form-footer { text-align: center; margin-top: 20px; color: #666; }" +
            ".form-footer a { color: #667eea; text-decoration: none; font-weight: 600; }" +
            ".dashboard { background: white; padding: 40px; border-radius: 15px; box-shadow: 0 10px 40px rgba(0,0,0,0.1); }" +
            ".student-profile { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 30px; border-radius: 15px; margin-bottom: 30px; color: white; box-shadow: 0 5px 20px rgba(102,126,234,0.3); }" +
            ".student-profile h2 { margin-bottom: 20px; font-size: 24px; }" +
            ".profile-info { background: rgba(255,255,255,0.1); padding: 20px; border-radius: 10px; backdrop-filter: blur(10px); }" +
            ".profile-info p { margin: 10px 0; font-size: 16px; line-height: 1.8; }" +
            ".profile-info strong { font-weight: 600; margin-right: 10px; }" +
            ".dashboard-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; padding-bottom: 20px; border-bottom: 2px solid #f0f0f0; flex-wrap: wrap; }" +
            ".dashboard-actions { display: flex; gap: 15px; flex-wrap: wrap; }" +
            ".admin-filters { display: flex; gap: 15px; margin-bottom: 20px; flex-wrap: wrap; }" +
            ".admin-filters select { padding: 10px; border: 2px solid #e0e0e0; border-radius: 8px; font-size: 14px; min-width: 150px; }" +
            ".complaints-section h3 { color: #333; margin-bottom: 20px; }" +
            ".complaint-card { background: #f9f9f9; padding: 20px; border-radius: 10px; margin-bottom: 15px; border-left: 4px solid #667eea; }" +
            ".complaint-card h4 { color: #333; margin-bottom: 10px; }" +
            ".complaint-meta { display: flex; gap: 20px; font-size: 14px; color: #666; flex-wrap: wrap; margin-bottom: 10px; }" +
            ".complaint-details { margin-top: 10px; padding-top: 10px; border-top: 1px solid #e0e0e0; }" +
            ".complaint-actions { margin-top: 15px; padding-top: 15px; border-top: 1px solid #e0e0e0; display: flex; gap: 10px; flex-wrap: wrap; }" +
            ".status-select { padding: 8px; border: 2px solid #e0e0e0; border-radius: 5px; }" +
            ".status-badge { padding: 5px 15px; border-radius: 20px; font-size: 12px; font-weight: 600; }" +
            ".status-PENDING { background: #fff3cd; color: #856404; }" +
            ".status-IN_PROGRESS { background: #cce5ff; color: #004085; }" +
            ".status-RESOLVED { background: #d4edda; color: #155724; }" +
            ".status-CLOSED { background: #d1ecf1; color: #0c5460; }" +
            "footer { background: rgba(255,255,255,0.95); text-align: center; padding: 20px; margin-top: 40px; color: #666; }" +
            "@media (max-width: 768px) { .hero h1 { font-size: 32px; } .buttons { flex-direction: column; } .dashboard-header { flex-direction: column; gap: 15px; } }";
    }

    private static String getJavaScript() {
        return "function loadComplaints() {" +
            "  fetch('/api/my-complaints')" +
            "    .then(res => res.json())" +
            "    .then(data => {" +
            "      const container = document.getElementById('complaints-list');" +
            "      if (data.length === 0) {" +
            "        container.innerHTML = '<p style=\"color:#666;text-align:center;padding:40px;\">No complaints submitted yet. Submit your first complaint!</p>';" +
            "        return;" +
            "      }" +
            "      container.innerHTML = data.map(c => `" +
            "        <div class='complaint-card'>" +
            "          <h4>${c.title}</h4>" +
            "          <div class='complaint-meta'>" +
            "            <span><strong>Category:</strong> ${c.category}</span>" +
            "            <span><strong>Priority:</strong> ${c.priority}</span>" +
            "            <span class='status-badge status-${c.status}'>${c.status.replace('_', ' ')}</span>" +
            "            <span><strong>Date:</strong> ${c.date}</span>" +
            "          </div>" +
            "          <div class='complaint-details'>" +
            "            <p><strong>Description:</strong></p>" +
            "            <p>${c.description || 'No description'}</p>" +
            "          </div>" +
            "          <div class='complaint-actions'>" +
            "            <button class='btn-info' onclick=\"toggleDetails('${c.id}')\">View Details</button>" +
            "          </div>" +
            "          <div id='details-${c.id}' style='display:none; padding:12px; border-top:1px solid #e0e0e0; margin-top:10px;'>" +
            "            <p><strong>Name:</strong> ${c.studentName || 'Unknown'}</p>" +
            "            <p><strong>Department:</strong> ${c.studentDepartment || 'Unknown'}</p>" +
            "            <p><strong>Email:</strong> ${c.studentEmail || 'Unknown'}</p>" +
            "            <p><strong>Contact:</strong> ${c.studentContact || 'Unknown'}</p>" +
            "          </div>" +
            "        </div>" +
            "      `).join('');" +
            "    })" +
            "    .catch(err => {" +
            "      document.getElementById('complaints-list').innerHTML = '<p style=\"color:red;\">Error loading complaints</p>';" +
            "    });" +
            "}" +
            "let allComplaintsData = [];" +
            "function loadAllComplaints() {" +
            "  fetch('/api/all-complaints')" +
            "    .then(res => res.json())" +
            "    .then(data => {" +
            "      allComplaintsData = data;" +
            "      displayComplaints(data);" +
            "    })" +
            "    .catch(err => {" +
            "      document.getElementById('admin-complaints-list').innerHTML = '<p style=\"color:red;\">Error loading complaints</p>';" +
            "    });" +
            "}" +
            "function displayComplaints(data) {" +
            "  const container = document.getElementById('admin-complaints-list');" +
            "  if (data.length === 0) {" +
            "    container.innerHTML = '<p style=\"color:#666;text-align:center;padding:40px;\">No complaints found.</p>';" +
            "    return;" +
            "  }" +
            "  container.innerHTML = data.map(c => `" +
            "    <div class='complaint-card'>" +
            "      <h4>${c.title}</h4>" +
            "      <div class='complaint-meta'>" +
            "        <span><strong>ID:</strong> ${c.id}</span>" +
            "        <span><strong>Student:</strong> ${c.studentId}</span>" +
            "        <span><strong>Category:</strong> ${c.category}</span>" +
            "        <span><strong>Priority:</strong> ${c.priority}</span>" +
            "        <span class='status-badge status-${c.status}'>${c.status.replace('_', ' ')}</span>" +
            "        <span><strong>Date:</strong> ${c.date}</span>" +
            "      </div>" +
            "      <div class='complaint-details'>" +
            "        <p><strong>Description:</strong></p>" +
            "        <p>${c.description || 'No description'}</p>" +
            "      </div>" +
            "      <div class='complaint-actions'>" +
            "        <button class='btn-info' onclick=\"toggleDetails('${c.id}')\">View Details</button>" +
            "        <select class='status-select' id='status-${c.id}'>" +
            "          <option value='PENDING' ${c.status === 'PENDING' ? 'selected' : ''}>Pending</option>" +
            "          <option value='IN_PROGRESS' ${c.status === 'IN_PROGRESS' ? 'selected' : ''}>In Progress</option>" +
            "          <option value='RESOLVED' ${c.status === 'RESOLVED' ? 'selected' : ''}>Resolved</option>" +
            "          <option value='CLOSED' ${c.status === 'CLOSED' ? 'selected' : ''}>Closed</option>" +
            "        </select>" +
            "        <button class='btn-success' onclick=\"updateStatus('${c.id}')\">Update Status</button>" +
            "        <button class='btn-danger' onclick=\"deleteComplaint('${c.id}')\">Delete</button>" +
            "      </div>" +
            "      <div id='details-${c.id}' style='display:none; padding:12px; border-top:1px solid #e0e0e0; margin-top:10px;'>" +
            "            <p><strong>Name:</strong> ${c.studentName || 'Unknown'}</p>" +
            "            <p><strong>Department:</strong> ${c.studentDepartment || 'Unknown'}</p>" +
            "            <p><strong>Email:</strong> ${c.studentEmail || 'Unknown'}</p>" +
            "            <p><strong>Contact:</strong> ${c.studentContact || 'Unknown'}</p>" +
            "          </div>" +
            "    </div>" +
            "  `).join('');" +
            "}" +
            "function filterComplaints() {" +
            "  const statusFilter = document.getElementById('statusFilter').value;" +
            "  const categoryFilter = document.getElementById('categoryFilter').value;" +
            "  let filtered = allComplaintsData;" +
            "  if (statusFilter !== 'ALL') {" +
            "    filtered = filtered.filter(c => c.status === statusFilter);" +
            "  }" +
            "  if (categoryFilter !== 'ALL') {" +
            "    filtered = filtered.filter(c => c.category === categoryFilter);" +
            "  }" +
            "  displayComplaints(filtered);" +
            "}" +
            "function refreshComplaints() {" +
            "  loadAllComplaints();" +
            "}" +
            "function updateStatus(complaintId) {" +
            "  const newStatus = document.getElementById('status-' + complaintId).value;" +
            "  const feedback = prompt('Enter feedback (optional):') || '';" +
            "  fetch('/api/update-status', {" +
            "    method: 'POST'," +
            "    headers: {'Content-Type': 'application/x-www-form-urlencoded'}," +
            "    body: 'complaintId=' + complaintId + '&status=' + newStatus + '&feedback=' + encodeURIComponent(feedback)" +
            "  })" +
            "  .then(res => res.json())" +
            "  .then(data => {" +
            "    if (data.success) {" +
            "      alert('Status updated successfully!');" +
            "      loadAllComplaints();" +
            "    }" +
            "  })" +
            "  .catch(err => alert('Error updating status'));" +
            "}" +
            "function deleteComplaint(complaintId) {" +
            "  if (!confirm('Are you sure you want to delete this complaint?')) return;" +
            "  fetch('/api/delete-complaint', {" +
            "    method: 'POST'," +
            "    headers: {'Content-Type': 'application/x-www-form-urlencoded'}," +
            "    body: 'complaintId=' + complaintId" +
            "  })" +
            "  .then(res => res.json())" +
            "  .then(data => {" +
            "    if (data.success) {" +
            "      alert('Complaint deleted successfully!');" +
            "      loadAllComplaints();" +
            "    }" +
            "  })" +
            "  .catch(err => alert('Error deleting complaint'));" +
            "}" +
            "function toggleDetails(id) {" +
            "  const el = document.getElementById('details-' + id);" +
            "  if (!el) return;" +
            "  el.style.display = (el.style.display === 'none' || el.style.display === '') ? 'block' : 'none';" +
            "}" +
            "function loadUsers() {" +
            "  fetch('/api/all-students', { headers: { 'X-Admin-Token': 'local-admin-secret-please-change' } })" +
            "    .then(res => { if (!res.ok) throw new Error('Unauthorized or server error'); return res.json(); })" +
            "    .then(data => {" +
            "      const container = document.getElementById('users-list');" +
            "      if (!data || data.length === 0) { container.innerHTML = '<p style=\"color:#666;text-align:center;padding:20px;\">No users found.</p>'; return; }" +
            "      container.innerHTML = data.map(u => `" +
            "        <div class='complaint-card'>" +
            "          <h4>${u.name} (${u.studentId})</h4>" +
            "          <div class='complaint-meta'>" +
            "            <span><strong>Email:</strong> ${u.email}</span>" +
            "            <span><strong>Dept:</strong> ${u.department}</span>" +
            "            <span><strong>Contact:</strong> ${u.contactNumber}</span>" +
            "          </div>" +
            "        </div>" +
            "      `).join('');" +
            "    })" +
            "    .catch(err => { document.getElementById('users-list').innerHTML = '<p style=\"color:red;\">Error loading users</p>'; });" +
            "}";
    }
}
