package com.oakridge.util;

import com.sun.net.httpserver.HttpExchange;

public class CorsUtil {
    public static boolean handlePreflight(HttpExchange ex) {
        if ("OPTIONS".equals(ex.getRequestMethod())) {
            ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET,POST,DELETE,OPTIONS");
            ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type,Authorization");
            try {
                ex.sendResponseHeaders(204, 0);
                ex.getResponseBody().close();
            } catch (Exception ignored) {}
            return true;
        }
        return false;
    }

    public static void addCorsHeaders(HttpExchange ex) {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET,POST,DELETE,OPTIONS");
        ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type,Authorization");
    }
}