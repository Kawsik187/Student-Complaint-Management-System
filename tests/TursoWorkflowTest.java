import com.google.gson.*;
import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Test the cloud adapter against SQLite behind a loopback SQL-over-HTTP fixture. */
public class TursoWorkflowTest {
    private static final Gson JSON = new Gson();

    private static String pipeline(String body, LocalStore local) throws Exception {
        var requests = JsonParser.parseString(body).getAsJsonObject().getAsJsonArray("requests");
        if (!requests.get(1).getAsJsonObject().get("type").getAsString().equals("close"))
            throw new IllegalArgumentException();
        var stmt = requests.get(0).getAsJsonObject().getAsJsonObject("stmt");
        List<Object> args = new ArrayList<>();
        for (var entry:stmt.getAsJsonArray("args")) {
            var arg = entry.getAsJsonObject();
            args.add(switch (arg.get("type").getAsString()) {
                case "null" -> null;
                case "integer" -> arg.get("value").getAsInt();
                case "text" -> arg.get("value").getAsString();
                default -> throw new IllegalArgumentException();
            });
        }
        var result = local.execute(stmt.get("sql").getAsString(),args.toArray());
        var keys = result.rows().isEmpty() ? List.<String>of() : List.copyOf(result.rows().get(0).keySet());
        var cols = keys.stream().map(key -> Map.of("name",key)).toList();
        var rows = result.rows().stream().map(row -> keys.stream().map(key -> row.get(key)==null
                ? Map.of("type","null") : Map.of("type","text","value",row.get(key))).toList()).toList();
        var data = Map.of("cols",cols,"rows",rows,"affected_row_count",result.changed());
        return JSON.toJson(Map.of("results",List.of(
                Map.of("type","ok","response",Map.of("type","execute","result",data)),
                Map.of("type","ok","response",Map.of("type","close")))));
    }

    public static void main(String[] args) throws Exception {
        Path db = Files.createTempFile("turso-test-", ".db");
        System.setProperty("grievance.db",db.toString());
        System.setProperty("grievance.host","127.0.0.1");
        var fixture = HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        try (var local = new LocalStore()) {
            fixture.createContext("/v2/pipeline", x -> {
                try (x) {
                    if (!"Bearer test-only".equals(x.getRequestHeaders().getFirst("Authorization"))) {
                        x.sendResponseHeaders(401,-1);
                        return;
                    }
                    byte[] response;
                    try {
                        response = pipeline(new String(x.getRequestBody().readAllBytes(),StandardCharsets.UTF_8),
                                local).getBytes(StandardCharsets.UTF_8);
                    } catch (Exception e) {
                        x.sendResponseHeaders(400,-1);
                        return;
                    }
                    x.sendResponseHeaders(200,response.length);
                    x.getResponseBody().write(response);
                }
            });
            fixture.start();
            var store = new TursoStore(URI.create("http://127.0.0.1:"+fixture.getAddress().getPort()),"test-only");
            var first = new GrievanceRedressalSystem(store,"fixture-password");
            first.registerStudent("S99","Test","test@example.org","IT","12345678","password");
            String id = first.submitComplaint("S99","Library","Second floor","LIBRARY");
            first.updateStatus(id,"RESOLVED","Fixed");
            var reopened = new GrievanceRedressalSystem(store,"fixture-password");
            reopened.loadData("S99",false);
            if (!reopened.authenticateStudent("S99","password") || reopened.authenticateAdmin("admin123")
                    || !reopened.getComplaint(id).getFeedback().equals("Fixed")
                    || reopened.getNotifications("S99").size()!=2) throw new AssertionError();
            reopened.deleteComplaint(id);
            first.loadData();
            if (first.getComplaint(id)!=null) throw new AssertionError();
            System.out.println("SQL over HTTP workflow passed");
            if (args.length==1) {
                GrievanceWebServer.startWebServer(reopened,18080,true);
                try {
                    if (new ProcessBuilder("node",args[0]).inheritIO().start().waitFor()!=0) throw new AssertionError();
                } finally {
                    GrievanceWebServer.stopWebServer();
                }
            }
        } finally {
            fixture.stop(0);
            Files.deleteIfExists(db);
        }
    }
}
