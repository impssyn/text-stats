package ru.mephi.textstats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;

// Запускается против работающего контейнера, адрес передаётся в -De2e.url
class StatsE2EIT {

    private static final String URL = System.getProperty("e2e.url", "http://localhost:8080");

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void userOpensPageAndGetsStatsForText() throws Exception {
        HttpResponse<String> page = send(HttpRequest.newBuilder(URI.create(URL + "/")).build());
        assertEquals(200, page.statusCode());
        assertTrue(page.body().contains("Посчитать"));

        HttpResponse<String> response = postText("Мама мыла раму.\nРама была большая, мама устала.");
        assertEquals(200, response.statusCode());

        JsonObject stats = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals(2, stats.get("lines").getAsInt());
        assertEquals(8, stats.get("words").getAsInt());
        assertEquals(7, stats.get("uniqueWords").getAsInt());
        assertEquals(2, stats.getAsJsonObject("topWords").get("мама").getAsInt());
    }

    @Test
    void userGetsErrorForEmptyText() throws Exception {
        HttpResponse<String> response = postText("  ");

        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("Текст пустой"));
    }

    private HttpResponse<String> postText(String text) throws Exception {
        return send(HttpRequest.newBuilder(URI.create(URL + "/api/stats"))
                .POST(HttpRequest.BodyPublishers.ofString(text))
                .build());
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
