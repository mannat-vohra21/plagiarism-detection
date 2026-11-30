import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;


public class Server {

   
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/compare", new CompareHandler());
        server.start();
        System.out.println("Server running at http://localhost:8080/compare");
    }

    
    static class CompareHandler implements HttpHandler {

        private SimilarityService service = new SimilarityService();
        private ReportWriter writer = new ReportWriter();

        
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);
            String method = exchange.getRequestMethod();

            if (method.equals("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }
            if (!method.equals("POST")) {
                sendJson(exchange, 405, errorJson("Use POST"));
                return;
            }

            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            HashMap<String, String> form = parseForm(body);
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

        
        private void addCorsHeaders(HttpExchange exchange) {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        }

        
        private HashMap<String, String> parseForm(String body) {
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

        
        private String errorJson(String message) {
            return "{\"error\":\"" + message.replace("\"", "\\\"") + "\"}";
        }

        
        private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(status, bytes.length);
            OutputStream out = exchange.getResponseBody();
            out.write(bytes);
            out.close();
        }
    }
}
