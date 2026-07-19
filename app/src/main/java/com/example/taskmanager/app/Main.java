package com.example.taskmanager.app;

import com.example.taskmanager.app.http.TaskHttpHandler;
import com.example.taskmanager.core.repository.InMemoryTaskRepository;
import com.example.taskmanager.core.service.TaskService;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Application entry point. Wires the core {@link TaskService} to a lightweight
 * HTTP server (JDK built-in, zero extra runtime dependencies) exposing a
 * small REST API for managing tasks.
 */
public final class Main {

    private static final int DEFAULT_PORT = 8080;

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        int port = resolvePort(args);

        TaskService taskService = new TaskService(new InMemoryTaskRepository());

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/tasks", new TaskHttpHandler(taskService));
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();

        System.out.printf("Task Manager listening on http://localhost:%d/tasks%n", port);
    }

    private static int resolvePort(String[] args) {
        if (args.length > 0) {
            return Integer.parseInt(args[0]);
        }
        String envPort = System.getenv("PORT");
        return envPort != null ? Integer.parseInt(envPort) : DEFAULT_PORT;
    }
}
