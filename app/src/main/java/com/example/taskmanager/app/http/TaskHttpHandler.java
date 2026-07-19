package com.example.taskmanager.app.http;

import com.example.taskmanager.core.exception.TaskNotFoundException;
import com.example.taskmanager.core.model.Task;
import com.example.taskmanager.core.model.TaskStatus;
import com.example.taskmanager.core.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles every request under {@code /tasks}:
 *
 * <pre>
 *   GET    /tasks           -> list all tasks
 *   POST   /tasks           -> create a task            body: {"title": "...", "description": "..."}
 *   GET    /tasks/{id}      -> fetch one task
 *   PATCH  /tasks/{id}      -> update status             body: {"status": "IN_PROGRESS"}
 *   DELETE /tasks/{id}      -> delete a task
 * </pre>
 */
public class TaskHttpHandler implements HttpHandler {

    private static final Pattern ID_PATH = Pattern.compile("^/tasks/([^/]+)$");

    private final TaskService taskService;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    public TaskHttpHandler(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            route(exchange);
        } catch (TaskNotFoundException e) {
            writeJson(exchange, 404, Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            writeJson(exchange, 400, Map.of("error", e.getMessage()));
        } catch (Exception e) {
            writeJson(exchange, 500, Map.of("error", "Internal server error"));
        } finally {
            exchange.close();
        }
    }

    private void route(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        Matcher idMatcher = ID_PATH.matcher(path);

        if ("/tasks".equals(path) && "GET".equals(method)) {
            handleList(exchange);
        } else if ("/tasks".equals(path) && "POST".equals(method)) {
            handleCreate(exchange);
        } else if (idMatcher.matches() && "GET".equals(method)) {
            handleGet(exchange, idMatcher.group(1));
        } else if (idMatcher.matches() && "PATCH".equals(method)) {
            handleUpdateStatus(exchange, idMatcher.group(1));
        } else if (idMatcher.matches() && "DELETE".equals(method)) {
            handleDelete(exchange, idMatcher.group(1));
        } else {
            writeJson(exchange, 404, Map.of("error", "No such route"));
        }
    }

    private void handleList(HttpExchange exchange) throws IOException {
        List<Task> tasks = taskService.listTasks();
        writeJson(exchange, 200, tasks);
    }

    private void handleCreate(HttpExchange exchange) throws IOException {
        CreateTaskRequest request = objectMapper.readValue(exchange.getRequestBody(), CreateTaskRequest.class);
        Task created = taskService.createTask(request.title(), request.description());
        writeJson(exchange, 201, created);
    }

    private void handleGet(HttpExchange exchange, String id) throws IOException {
        Task task = taskService.getTask(id);
        writeJson(exchange, 200, task);
    }

    private void handleUpdateStatus(HttpExchange exchange, String id) throws IOException {
        UpdateStatusRequest request = objectMapper.readValue(exchange.getRequestBody(), UpdateStatusRequest.class);
        Task updated = taskService.updateStatus(id, TaskStatus.valueOf(request.status()));
        writeJson(exchange, 200, updated);
    }

    private void handleDelete(HttpExchange exchange, String id) throws IOException {
        taskService.deleteTask(id);
        exchange.sendResponseHeaders(204, -1);
    }

    private void writeJson(HttpExchange exchange, int statusCode, Object body) throws IOException {
        byte[] bytes = objectMapper.writeValueAsBytes(body);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes, 0, bytes.length);
        }
    }

    /** Request payload for {@code POST /tasks}. */
    public record CreateTaskRequest(String title, String description) {
    }

    /** Request payload for {@code PATCH /tasks/{id}}. */
    public record UpdateStatusRequest(String status) {
    }
}
