package com.oakridge;

import com.oakridge.dao.DatabasePool;
import com.oakridge.handler.*;
import com.oakridge.handler.RestaurantHandler;
import com.oakridge.util.TokenManager;
import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
import java.util.concurrent.*;

public class OakridgeServer {
    private static final int PORT = 8081;
    private static final int THREAD_POOL_SIZE = 10;

    private final HttpServer server;
    private final ThreadPoolExecutor executor;
    private final DatabasePool databasePool;
    private final TokenManager tokenManager;
    private final LogQueue logQueue;

    public OakridgeServer() throws Exception {
        this.server = HttpServer.create(new InetSocketAddress(PORT), 0);
        this.executor = new ThreadPoolExecutor(
            THREAD_POOL_SIZE, THREAD_POOL_SIZE, 0L, TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<>());
        this.databasePool = DatabasePool.getInstance();
        this.tokenManager = TokenManager.getInstance();
        this.logQueue = new LogQueue();

        registerContexts();
        setupShutdownHook();
    }

    private void registerContexts() {
        server.createContext("/api/auth/login", new AuthHandler());
        server.createContext("/api/auth/logout", new AuthHandler());
        server.createContext("/api/submissions", new SubmissionHandler());
        server.createContext("/api/restaurant/feedback", new FeedbackHandler());
        server.createContext("/api/restaurants", new RestaurantHandler());
        server.createContext("/api/health/appointment", new AppointmentHandler());
        server.createContext("/api/health/appointments", new AppointmentHandler());
        server.createContext("/api/health/upcoming", new AppointmentHandler());
        server.createContext("/api/panic", new PanicHandler());
        server.createContext("/api/dashboard/stats", new StatsHandler());
        server.createContext("/api/dashboard/safety", new StatsHandler());
        server.createContext("/api/health", ex -> {
            ex.sendResponseHeaders(200, 0);
            ex.getResponseBody().write("OK".getBytes());
            ex.close();
        });

        server.setExecutor(executor);
    }

    private void setupShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down server...");
            logQueue.stop();
            try { logQueue.join(); } catch (InterruptedException ignored) {}
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
            databasePool.shutdown();
            tokenManager.cleanupExpired();
            server.stop(0);
            System.out.println("Server stopped.");
        }));
    }

    public void start() {
        server.start();
        System.out.println("Oakridge Server running on http://localhost:" + PORT);
        logQueue.put("Server started on port " + PORT);
    }

    public static void main(String[] args) throws Exception {
        OakridgeServer server = new OakridgeServer();
        server.start();
    }

    static class LogQueue {
        private final BlockingQueue<String> queue = new LinkedBlockingQueue<>();
        private final Thread consumerThread;
        private volatile boolean stopped = false;

        LogQueue() {
            this.consumerThread = new Thread(() -> {
                while (!stopped) {
                    try {
                        String msg = queue.take();
                        System.out.println("[LOG] " + msg);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });
            consumerThread.setDaemon(true);
            consumerThread.start();
        }

        public void put(String msg) {
            if (!stopped) queue.offer(msg);
        }

        public void join() throws InterruptedException {
            consumerThread.join();
        }

        public void stop() {
            stopped = true;
            consumerThread.interrupt();
        }

    }
}