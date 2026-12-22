package ru.mephi.textstats;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;

public class StatsServer {

    private static final int MAX_BODY_BYTES = 1024 * 1024;
    private static final int TOP_WORDS = 5;
    private static final int THREADS = 4;
    private static final String JSON = "application/json; charset=utf-8";
    private static final String HTML = "text/html; charset=utf-8";

    private final Gson gson = new Gson();
    private final String version;

    public StatsServer(String version) {
        this.version = version;
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::handlePage);
        server.createContext("/health", this::handleHealth);
        server.createContext("/api/stats", this::handleStats);
        server.setExecutor(Executors.newFixedThreadPool(THREADS));
        server.start();
    }

    private void handlePage(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestURI().getPath().equals("/")) {
            sendError(exchange, 404, "Страница не найдена");
            return;
        }
        try (InputStream page = StatsServer.class.getResourceAsStream("/index.html")) {
            send(exchange, 200, HTML, page.readAllBytes());
        }
    }

    private void handleHealth(HttpExchange exchange) throws IOException {
        sendJson(exchange, 200, Map.of("status", "ok", "version", version));
    }

    private void handleStats(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            sendError(exchange, 405, "Нужен метод POST");
            return;
        }
        byte[] body = exchange.getRequestBody().readNBytes(MAX_BODY_BYTES + 1);
        if (body.length > MAX_BODY_BYTES) {
            sendError(exchange, 413, "Текст больше 1 МБ");
            return;
        }
        String text = new String(body, StandardCharsets.UTF_8);
        if (text.isBlank()) {
            sendError(exchange, 400, "Текст пустой");
            return;
        }

        TextStats stats = new TextStats(text.lines().toList());
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("lines", stats.getLineCount());
        response.put("words", stats.getWordCount());
        response.put("uniqueWords", stats.getUniqueWordCount());
        Map<String, Integer> topWords = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : stats.getTopWords(TOP_WORDS)) {
            topWords.put(entry.getKey(), entry.getValue());
        }
        response.put("topWords", topWords);
        sendJson(exchange, 200, response);
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, Map.of("error", message));
    }

    private void sendJson(HttpExchange exchange, int status, Object value) throws IOException {
        send(exchange, status, JSON, gson.toJson(value).getBytes(StandardCharsets.UTF_8));
    }

    private void send(HttpExchange exchange, int status, String contentType, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }
}
