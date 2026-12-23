import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import java.util.List;

public class WorkflowTest {
    private static final HttpClient client = HttpClient.newBuilder()
            .cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).build();

    private static String request(String path, String data, int expected) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + GrievanceWebServer.port() + path));
        if (data != null) builder.header("Content-Type","application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(data));
        var response = client.send(builder.build(),HttpResponse.BodyHandlers.ofString());
        if (response.statusCode()!=expected) throw new AssertionError(path+" "+response.statusCode()+" "+response.body());
        return response.body();
    }

    private static void check(boolean value) {
        if (!value) throw new AssertionError();
    }

    public static void main(String[] args) throws Exception {
        Path db = Files.createTempFile("campus-test-", ".db");
        System.setProperty("grievance.db",db.toString());
        System.setProperty("grievance.port","0");
        System.setProperty("grievance.host","127.0.0.1");
        GrievanceWebServer.startWebServer();
        GrievanceRedressalSystem desktop = new GrievanceRedressalSystem();
        try {
            check(request("/",null,200).contains("Campus desk"));
            request("/api/all-complaints",null,401);
            String student = "studentId=S01&password=pass123";
            String registration = student+"&name=Test&department=IT&email=test%40example.com&contactNumber=123456";
            request("/api/register",registration,303);
            request("/api/register",registration,400);
            request("/api/login",student,303);
            request("/api/all-students",null,403);
            request("/api/update-status","complaintId=C001&status=CLOSED",403);
            request("/api/submit-complaint","title=Lighting&description=Reading+room&category=LIBRARY&priority=1",303);
            desktop.loadData();
            Complaint first = desktop.getComplaint("C001");
            check(first.getPriorityString().equals("HIGH"));
            desktop.registerStudent("S010","Another","another@example.com","IT","123456","pass123");
            String second = desktop.submitComplaint("S010","Lights","Second floor","FACILITIES");
            check(!request("/api/my-complaints",null,200).contains(second));
            check(!request("/api/notifications",null,200).contains(second));
            desktop.updateStatus("C001","RESOLVED","Lights replaced");
            check(request("/api/my-complaints",null,200).contains("Lights replaced"));
            check(request("/api/notifications",null,200).contains("RESOLVED"));
            request("/api/logout",null,303);
            request("/api/my-complaints",null,401);
            request("/api/login","studentId=ADMIN&password=admin123",303);
            request("/api/update-status","complaintId=C001&status=INVALID",400);
            request("/api/update-status","complaintId=C001&status=IN_PROGRESS&feedback=Reopened",200);
            desktop.loadData();
            check(desktop.getComplaint("C001").getResolutionDate()==null);
            check(desktop.getComplaint("C001").getFeedback().equals("Reopened"));
            request("/api/delete-complaint","complaintId="+second,200);
            desktop.loadData();
            check(desktop.getComplaint(second)==null && desktop.getComplaint("C001")!=null);
            check(!desktop.submitComplaint("S01","Third","Test","SAFETY").equals(second));
            check(GrievanceRedressalApp.csv("line,one","say \"hi\"").equals("\"line,one\",\"say \"\"hi\"\"\""));
            System.out.println("Workflow checks passed");
        } finally {
            desktop.closeConnection();
            GrievanceWebServer.stopWebServer();
            for (String suffix : List.of("-shm","-wal","")) Files.deleteIfExists(Path.of(db+suffix));
        }
    }
}
