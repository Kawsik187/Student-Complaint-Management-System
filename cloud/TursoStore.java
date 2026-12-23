import com.google.gson.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.sql.SQLException;
import java.time.Duration;
import java.util.*;

/** Render-only adapter for Turso's SQL over HTTP protocol. */
final class TursoStore implements CampusStore {
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private final URI endpoint;
    private final String token;

    TursoStore(String url, String token) {
        this(URI.create(url.replaceFirst("^(libsql|turso)://","https://")),token);
        String host = endpoint.getHost();
        if (!"https".equals(endpoint.getScheme()) || host==null || !host.endsWith(".turso.io")
                || endpoint.getUserInfo()!=null || endpoint.getPort()!=-1)
            throw new IllegalArgumentException("Expected a Turso database URL");
    }

    // The test suite supplies a loopback HTTP fixture.
    TursoStore(URI origin, String token) {
        this.endpoint = origin.resolve("/v2/pipeline");
        this.token = token;
    }

    public Result execute(String sql, Object... params) throws SQLException {
        JsonArray args = new JsonArray();
        for (Object value : params) {
            JsonObject arg = new JsonObject();
            arg.addProperty("type", value==null ? "null" : value instanceof Number ? "integer" : "text");
            if (value!=null) arg.addProperty("value",value.toString());
            args.add(arg);
        }
        var stmt = Map.of("sql",sql,"args",args);
        var requests = List.of(Map.of("type","execute","stmt",stmt), Map.of("type","close"));
        String body = new Gson().toJson(Map.of("requests",requests));
        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .header("Authorization","Bearer "+token).header("Content-Type","application/json")
                .timeout(Duration.ofSeconds(15)).POST(HttpRequest.BodyPublishers.ofString(body)).build();
        try {
            var response = http.send(request,HttpResponse.BodyHandlers.ofString());
            if (response.statusCode()!=200) throw new SQLException("Database HTTP status "+response.statusCode());
            JsonObject item = JsonParser.parseString(response.body()).getAsJsonObject()
                    .getAsJsonArray("results").get(0).getAsJsonObject();
            if (!item.get("type").getAsString().equals("ok")) throw new SQLException("Database rejected the operation");
            JsonObject result = item.getAsJsonObject("response").getAsJsonObject("result");
            var columns = result.getAsJsonArray("cols");
            List<Map<String,String>> rows = new ArrayList<>();
            for (JsonElement element : result.getAsJsonArray("rows")) {
                Map<String,String> row = new HashMap<>();
                for (int i=0; i<columns.size(); i++) {
                    String key = columns.get(i).getAsJsonObject().get("name").getAsString();
                    var value = element.getAsJsonArray().get(i).getAsJsonObject().get("value");
                    row.put(key,value==null || value.isJsonNull() ? null : value.getAsString());
                }
                rows.add(row);
            }
            return new Result(result.get("affected_row_count").getAsInt(),rows);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new SQLException("Database request interrupted");
        } catch (IOException | RuntimeException ex) {
            throw new SQLException("Database request failed");
        }
    }
}
