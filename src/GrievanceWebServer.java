import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class GrievanceWebServer {
    private static final int PORT = Integer.getInteger("grievance.port", 8080);
    private static HttpServer server;
    private static GrievanceRedressalSystem system;
    private static boolean hosted;
    private record Session(String user, long expiry) {}
    private static final Map<String,Session> sessions = new HashMap<>();

    public static void main(String[] args) {
        try {
            startWebServer();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot start server on port " + PORT, e);
        }
    }

    public static void startWebServer() throws IOException {
        startWebServer(new GrievanceRedressalSystem(),PORT,false);
    }

    static void startWebServer(GrievanceRedressalSystem backend, int port, boolean cloud) throws IOException {
        hosted = cloud;
        system = backend;
        server = HttpServer.create(new InetSocketAddress(System.getProperty("grievance.host","0.0.0.0"),port),0);
        server.createContext("/", GrievanceWebServer::handle);
        server.start();
        System.out.println("Campus desk running at http://localhost:" + port());
    }

    static int port() {
        return server.getAddress().getPort();
    }

    public static void stopWebServer() {
        if (server != null) server.stop(0);
        if (system != null) system.closeConnection();
        sessions.clear();
    }

    private static void handle(HttpExchange x) throws IOException {
        x.getResponseHeaders().set("Cache-Control", "no-store");
        x.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        try {
            route(x);
        } catch (GrievanceException | IllegalArgumentException e) {
            sendResponse(x, 400, "{\"error\":" + quote(e.getMessage()) + "}");
        } catch (RuntimeException e) {
            e.printStackTrace();
            sendResponse(x, 500, "{\"error\":\"Could not complete the request. Please retry.\"}");
        } finally {
            x.close();
        }
    }

    private static void asset(HttpExchange x, String name, String type) throws IOException {
        String path = "web/" + name;
        try (InputStream in = GrievanceWebServer.class.getResourceAsStream("/" + path)) {
            String content = in != null ? new String(in.readAllBytes(), StandardCharsets.UTF_8)
                    : Files.readString(Files.exists(Path.of(path)) ? Path.of(path) : Path.of("src", path));
            x.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
            sendResponse(x, 200, content);
        }
    }

    private static void route(HttpExchange x) throws IOException, GrievanceException {
        String path = x.getRequestURI().getPath();
        String sid = Arrays.stream(Objects.toString(x.getRequestHeaders().getFirst("Cookie"), "").split(";"))
                .map(String::trim).filter(s -> s.startsWith("sessionId="))
                .map(s -> s.substring(10)).findFirst().orElse("");
        long now = System.currentTimeMillis();
        sessions.values().removeIf(session -> session.expiry() <= now);
        Session session = sessions.get(sid);
        String user = session == null ? null : session.user();
        boolean admin = "ADMIN".equals(user);
        boolean post = "POST".equals(x.getRequestMethod());
        String dashboard = admin ? "/admin-dashboard" : "/student-dashboard";
        switch (path) {
            case "/healthz": sendResponse(x,200,"{\"ok\":true}"); return;
            case "/app.css": asset(x, "app.css", "text/css"); return;
            case "/app.js": asset(x, "app.js", "text/javascript"); return;
            case "/", "/login", "/register":
                if (user != null) redirect(x, dashboard);
                else asset(x, "index.html", "text/html");
                return;
            case "/admin-dashboard", "/student-dashboard", "/submit-complaint":
                if (user == null) redirect(x, "/login");
                else if (admin != path.equals("/admin-dashboard")) redirect(x, dashboard);
                else asset(x, "index.html", "text/html");
                return;
        }
        if (!path.startsWith("/api/")) {
            sendResponse(x, 404, "{}");
            return;
        }
        if (Set.of("/api/login","/api/register","/api/submit-complaint","/api/update-status","/api/delete-complaint")
                .contains(path) && !post) {
            sendResponse(x, 405, "{\"error\":\"POST required\"}");
            return;
        }
        Map<String,String> data = post ? parseFormData(getRequestBody(x)) : Map.of();
        String id = data.getOrDefault("studentId","").strip();
        String password = data.getOrDefault("password","");

        switch (path) {
            case "/api/options":
                sendResponse(x, 200, "{\"role\":" + quote(user==null ? "" : admin ? "admin" : "student") + ",\"categories\":" + array(Arrays.asList(GrievanceRedressalSystem.CATEGORIES))
                        + ",\"departments\":" + array(Arrays.asList(GrievanceRedressalSystem.DEPARTMENTS))
                        + ",\"statuses\":" + array(Arrays.asList(GrievanceRedressalSystem.STATUSES))
                        + ",\"priorities\":" + Arrays.stream(GrievanceRedressalSystem.CATEGORIES)
                            .map(Complaint::determinePriority).toList() + "}");
                return;
            case "/api/login":
                if (!"ADMIN".equals(id)) system.loadData(id, true);
                if ("ADMIN".equals(id) ? system.authenticateAdmin(password) : system.authenticateStudent(id,password)) {
                    sessions.remove(sid);
                    String key = UUID.randomUUID().toString();
                    sessions.put(key,new Session(id,now + 8*60*60*1000L));
                    x.getResponseHeaders().add("Set-Cookie","sessionId=" + key + "; Path=/; HttpOnly; SameSite=Lax" + (hosted ? "; Secure" : ""));
                    redirect(x, "ADMIN".equals(id) ? "/admin-dashboard" : "/student-dashboard");
                } else redirect(x, "/login?error=credentials");
                return;
            case "/api/logout":
                sessions.remove(sid);
                x.getResponseHeaders().add("Set-Cookie","sessionId=; Path=/; HttpOnly; Max-Age=0");
                redirect(x,"/login");
                return;
            case "/api/register":
                system.loadData(id,true);
                system.registerStudent(id, field(data,"name"), field(data,"email"), field(data,"department"),
                        field(data,"contactNumber"), password);
                redirect(x,"/login?registered=1");
                return;
        }
        if (user == null) {
            sendResponse(x,401,"{\"error\":\"Sign in again to continue.\"}");
            return;
        }
        system.loadData(admin ? null : user,false);
        if (!admin) {
            switch (path) {
                case "/api/submit-complaint":
                    String category = field(data,"category");
                    int priority = data.containsKey("priority") ? Integer.parseInt(data.get("priority"))
                            : Complaint.determinePriority(category);
                    String ref = system.submitComplaint(user,field(data,"title"),field(data,"description"),category,priority);
                    redirect(x,"/student-dashboard?submitted=" + ref);
                    return;
                case "/api/my-complaints": sendResponse(x,200,complaintsToJSON(system.getComplaintsByStudent(user))); return;
                case "/api/profile": sendResponse(x,200,studentsToJSON(List.of(system.getStudent(user)))); return;
                case "/api/notifications": sendResponse(x,200,array(system.getNotifications(user))); return;
                default: sendResponse(x,403,"{\"error\":\"Administrator access required.\"}"); return;
            }
        }
        String ref = field(data,"complaintId");
        switch (path) {
            case "/api/all-complaints": sendResponse(x,200,complaintsToJSON(system.getAllComplaints())); return;
            case "/api/all-students": sendResponse(x,200,studentsToJSON(system.getAllStudents())); return;
            case "/api/all-complaints-csv":
                x.getResponseHeaders().set("Content-Type","text/tab-separated-values; charset=utf-8");
                sendResponse(x,200,complaintsToTSV(system.getAllComplaints()));
                return;
            case "/api/update-status": system.updateStatus(ref, field(data,"status"),data.get("feedback")); break;
            case "/api/delete-complaint": system.deleteComplaint(ref); break;
            default: sendResponse(x,404,"{\"error\":\"Unknown request\"}"); return;
        }
        sendResponse(x,200,"{\"success\":true}");
    }

    private static String field(Map<String,String> data, String key) {
        return data.getOrDefault(key,"").strip();
    }

    private static void redirect(HttpExchange x, String url) throws IOException {
        if ("application/json".equals(x.getRequestHeaders().getFirst("Accept"))) {
            sendResponse(x,200,"{\"redirect\":"+quote(url)+"}");
            return;
        }
        x.getResponseHeaders().set("Location",url);
        x.sendResponseHeaders(303,-1);
    }

    private static String array(List<String> items) {
        return items.stream().map(GrievanceWebServer::quote).collect(Collectors.joining(",", "[", "]"));
    }

    private static String quote(String value) {
        return "\"" + escapeJSON(value) + "\"";
    }

    private static String escapeJSON(String value) {
        StringBuilder out = new StringBuilder();
        for (char c : Objects.toString(value,"").toCharArray()) {
            if (c < 32) out.append(String.format("\\u%04x",(int)c));
            else {
                if (c == '"' || c == '\\') out.append('\\');
                out.append(c);
            }
        }
        return out.toString();
    }
    private static String getRequestBody(HttpExchange exchange) throws IOException {
        byte[] bytes = exchange.getRequestBody().readNBytes(65537);
        if (bytes.length > 65536) throw new IllegalArgumentException("Request too large");
        return new String(bytes,StandardCharsets.UTF_8);
    }

    private static Map<String, String> parseFormData(String formData) {
        Map<String, String> params = new HashMap<>();
        String[] pairs = formData.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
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

    private static String complaintsToJSON(List<Complaint> complaints) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < complaints.size(); i++) {
            Complaint c = complaints.get(i);
            json.append("{");
            json.append("\"id\":\"").append(c.getComplaintId()).append("\",");
            json.append("\"studentId\":\"").append(escapeJSON(c.getStudentId())).append("\",");
            // Include student details when available.
            Student student = system.getStudent(c.getStudentId());
            json.append("\"studentName\":").append(quote(student==null ? "" : student.getName())).append(",");
            json.append("\"studentEmail\":").append(quote(student==null ? "" : student.getEmail())).append(",");
            json.append("\"studentDepartment\":").append(quote(student==null ? "" : student.getDepartment())).append(",");
            json.append("\"studentContact\":").append(quote(student==null ? "" : student.getContactNumber())).append(",");
            json.append("\"title\":\"").append(escapeJSON(c.getTitle())).append("\",");
            json.append("\"description\":\"").append(escapeJSON(c.getDescription())).append("\",");
            json.append("\"category\":\"").append(escapeJSON(c.getCategory())).append("\",");
            json.append("\"status\":\"").append(escapeJSON(c.getStatus())).append("\",");
            json.append("\"priority\":\"").append(c.getPriorityString()).append("\",");
            // Format date for client display (no 'T' or nanos)
            DateTimeFormatter jsFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            json.append("\"feedback\":").append(quote(c.getFeedback())).append(",");
            json.append("\"assignedDepartment\":").append(quote(c.getAssignedDepartment())).append(",");
            json.append("\"resolved\":").append(quote(c.getResolutionDate()==null ? "" : c.getResolutionDate().format(jsFmt))).append(",");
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
            json.append("\"studentId\":\"").append(escapeJSON(s.getStudentId())).append("\",");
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

}
