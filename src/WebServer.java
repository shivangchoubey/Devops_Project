import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class WebServer {
    private final int port;
    private final QuoteProvider quoteProvider;
    private final MoodTracker moodTracker;
    private final HttpServer server;

    public WebServer(int port) throws IOException {
        this.port = port;
        this.quoteProvider = new QuoteProvider("data/quotes.txt");
        this.moodTracker = new MoodTracker("data/moods.txt");
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        initContexts();
    }

    private void initContexts() {
        server.createContext("/", this::handleStatic);
        server.createContext("/api/quote", this::handleQuote);
        server.createContext("/api/mood", this::handleMood);
        server.createContext("/api/moods", this::handleMoods);
        server.createContext("/api/health", (ex) -> {
            try {
                sendJson(ex, 200, "{\"status\":\"ok\"}");
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    public void start() throws InterruptedException {
        server.start();
        System.out.println("Web server started at http://localhost:" + port);
        // Keep main thread alive
        new CountDownLatch(1).await();
    }

    private void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        Path file = Path.of("web" + path).normalize();
        if (!file.startsWith(Path.of("web")) || !Files.exists(file)) {
            sendNotFound(ex);
            return;
        }
        String contentType = guessContentType(file.toString());
        byte[] bytes = Files.readAllBytes(file);
        ex.getResponseHeaders().add("Content-Type", contentType + "; charset=utf-8");
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void handleQuote(HttpExchange ex) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendMethodNotAllowed(ex);
            return;
        }
        String query = ex.getRequestURI().getQuery();
        String mood = null;
        if (query != null) {
            for (String part : query.split("&")) {
                String[] kv = part.split("=");
                if (kv.length == 2 && kv[0].equals("mood")) {
                    mood = java.net.URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
                    break;
                }
            }
        }
        String q = (mood == null) ? quoteProvider.getRandomQuote() : quoteProvider.getRandomQuote(mood);
        String json = String.format("{\"quote\": \"%s\"}", escapeJson(q));
        sendJson(ex, 200, json);
    }

    private void handleMood(HttpExchange ex) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            ex.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
            ex.sendResponseHeaders(204, -1);
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendMethodNotAllowed(ex);
            return;
        }
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String mood = parseJsonField(body, "mood");
        if (mood == null || mood.isBlank()) {
            sendJson(ex, 400, "{\"error\": \"missing mood\"}");
            return;
        }
        moodTracker.recordMood(mood);
        sendJson(ex, 200, String.format("{\"status\": \"ok\", \"mood\": \"%s\"}", escapeJson(mood)));
    }

    private void handleMoods(HttpExchange ex) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendMethodNotAllowed(ex);
            return;
        }
        try {
            List<String> lines = Files.readAllLines(Path.of("data/moods.txt"));
            StringBuilder sb = new StringBuilder();
            sb.append("{").append("\"moods\": [");
            for (int i = 0; i < lines.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append("\"").append(escapeJson(lines.get(i))).append("\"");
            }
            sb.append("]}");
            sendJson(ex, 200, sb.toString());
        } catch (IOException e) {
            sendJson(ex, 500, "{\"error\": \"could not read moods\"}");
        }
    }

    private void sendNotFound(HttpExchange ex) throws IOException {
        String resp = "Not found";
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(404, resp.length());
        try (OutputStream os = ex.getResponseBody()) {
            os.write(resp.getBytes(StandardCharsets.UTF_8));
        }
    }

    private void sendMethodNotAllowed(HttpExchange ex) throws IOException {
        System.out.println("Method not allowed: " + ex.getRequestMethod() + " " + ex.getRequestURI());
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(405, -1);
    }

    private void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] b = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(status, b.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(b);
        }
    }

    private String parseJsonField(String json, String field) {
        // very small and forgiving parser for {"mood":"happy"}
        String needle = "\"" + field + "\"";
        int idx = json.indexOf(needle);
        if (idx == -1) return null;
        int colon = json.indexOf(':', idx);
        if (colon == -1) return null;
        int start = json.indexOf('"', colon + 1);
        if (start == -1) return null;
        int end = json.indexOf('"', start + 1);
        if (end == -1) return null;
        return json.substring(start + 1, end);
    }



    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    private String guessContentType(String name) {
        if (name.endsWith(".html")) return "text/html";
        if (name.endsWith(".js")) return "application/javascript";
        if (name.endsWith(".css")) return "text/css";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }
}
