package com.example.taskmanager.app.http;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.taskmanager.core.repository.InMemoryTaskRepository;
import com.example.taskmanager.core.service.TaskService;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TaskHttpHandlerTest {

    private HttpServer server;
    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    void setUp() throws IOException {
        TaskService taskService = new TaskService(new InMemoryTaskRepository());
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/tasks", new TaskHttpHandler(taskService));
        server.start();
        client = HttpClient.newHttpClient();
        baseUrl = "http://localhost:" + server.getAddress().getPort();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void createAndFetchTask_roundTrips() throws Exception {
        HttpResponse<String> createResponse = post("/tasks", """
                {"title": "Write integration test", "description": "Cover the HTTP layer"}
                """);

        assertThat(createResponse.statusCode()).isEqualTo(201);
        assertThat(createResponse.body()).contains("Write integration test").contains("\"status\":\"TODO\"");

        HttpResponse<String> listResponse = get("/tasks");
        assertThat(listResponse.statusCode()).isEqualTo(200);
        assertThat(listResponse.body()).contains("Write integration test");
    }

    @Test
    void getUnknownTask_returns404() throws Exception {
        HttpResponse<String> response = get("/tasks/does-not-exist");

        assertThat(response.statusCode()).isEqualTo(404);
    }

    @Test
    void createTask_thenDelete_removesIt() throws Exception {
        HttpResponse<String> createResponse = post("/tasks", """
                {"title": "Temp", "description": ""}
                """);
        String id = extractId(createResponse.body());

        HttpResponse<String> deleteResponse = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/tasks/" + id)).DELETE().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(deleteResponse.statusCode()).isEqualTo(204);

        HttpResponse<String> getResponse = get("/tasks/" + id);
        assertThat(getResponse.statusCode()).isEqualTo(404);
    }

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        return client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + path))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private String extractId(String jsonBody) {
        // Minimal extraction for test purposes only; the app itself uses Jackson properly.
        int idx = jsonBody.indexOf("\"id\":\"");
        int start = idx + "\"id\":\"".length();
        int end = jsonBody.indexOf('"', start);
        return jsonBody.substring(start, end);
    }
}
