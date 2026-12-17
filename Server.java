import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;

// Starts a small web server on port 8080.
//   GET  /         -> the web page (frontend/index.html)
//   POST /compare  -> compare 2 documents
//   POST /analyze  -> compare 2 or more documents (every pair)
public class Server {

    private static final int MAX_DOCUMENTS = 10;

    // One service and one report writer are shared by all requests.
    private static SimilarityService service = new SimilarityService();
    private static ReportWriter writer = new ReportWriter();

    // Creates the server, adds the URLs and starts it.
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", new PageHandler());
        server.createContext("/compare", new CompareHandler());
        server.createContext("/analyze", new AnalyzeHandler());
        server.start();
        System.out.println("Open http://localhost:8080 in your browser");
    }

    // ---------- helper methods shared by the handlers ----------

    // Allows any website (origin) to call this server.
    private static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    // Turns "a=1&b=2" into a HashMap of key -> value.
    private static HashMap<String, String> parseForm(String body) {
        HashMap<String, String> form = new HashMap<>();
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                String value = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
                form.put(key, value);
            }
        }
        return form;
    }

    // Builds the JSON text for an error message.
    private static String errorJson(String message) {
        return "{\"error\":" + Json.quote(message) + "}";
    }

    // Sends an answer with the given status code and content type.
    private static void send(HttpExchange exchange, int status, String contentType, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        OutputStream out = exchange.getResponseBody();
        out.write(bytes);
        out.close();
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        send(exchange, status, "application/json; charset=UTF-8", json);
    }

    // Handles CORS preflight and wrong methods. Returns true when the request is already answered.
    private static boolean checkMethod(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange);
        String method = exchange.getRequestMethod();
        if (method.equals("OPTIONS")) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return true;
        }
        if (!method.equals("POST")) {
            sendJson(exchange, 405, errorJson("Use POST"));
            return true;
        }
        return false;
    }

    private static HashMap<String, String> readForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parseForm(body);
    }

    // ---------- handlers ----------

    // Shows the web page.
    static class PageHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            Path page = Paths.get("frontend", "index.html");
            if ((path.equals("/") || path.equals("/index.html")) && Files.exists(page)) {
                send(exchange, 200, "text/html; charset=UTF-8", Files.readString(page));
            } else {
                sendJson(exchange, 404, errorJson("Not found"));
            }
        }
    }

    // POST /compare : fields name1, text1, name2, text2
    static class CompareHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if (checkMethod(exchange)) {
                return;
            }
            HashMap<String, String> form = readForm(exchange);
            Document a = new Document(form.getOrDefault("name1", "Document 1"), form.get("text1"));
            Document b = new Document(form.getOrDefault("name2", "Document 2"), form.get("text2"));
            try {
                ComparisonReport report = service.compare(a, b);
                writer.addReport(report);
                sendJson(exchange, 200, report.toJson());
            } catch (EmptyDocumentException e) {
                sendJson(exchange, 400, errorJson(e.getMessage()));
            } catch (Exception e) {
                sendJson(exchange, 500, errorJson("Server error"));
            }
        }
    }

    // POST /analyze : fields name1, text1, name2, text2, name3, text3 ... (2 to 10 documents)
    static class AnalyzeHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if (checkMethod(exchange)) {
                return;
            }
            HashMap<String, String> form = readForm(exchange);
            ArrayList<Document> docs = new ArrayList<>();
            for (int i = 1; i <= MAX_DOCUMENTS && form.containsKey("text" + i); i++) {
                docs.add(new Document(form.getOrDefault("name" + i, "Document " + i), form.get("text" + i)));
            }
            if (docs.size() < 2) {
                sendJson(exchange, 400, errorJson("Send at least two documents (name1, text1, name2, text2 ...)"));
                return;
            }
            try {
                MultiReport report = service.compareAll(docs);
                for (ComparisonReport r : report.getReports()) {
                    writer.addReport(r);
                }
                sendJson(exchange, 200, report.toJson());
            } catch (EmptyDocumentException e) {
                sendJson(exchange, 400, errorJson(e.getMessage()));
            } catch (Exception e) {
                sendJson(exchange, 500, errorJson("Server error"));
            }
        }
    }
}
//hello