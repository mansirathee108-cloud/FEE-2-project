package com.oakridge.handler;

import com.oakridge.exception.*;
import com.oakridge.util.CorsUtil;
import com.oakridge.util.JsonUtil;
import com.oakridge.util.TokenManager;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public abstract class BaseHandler implements com.sun.net.httpserver.HttpHandler {
    protected final TokenManager tokenManager = new TokenManager();

    @Override
    public final void handle(HttpExchange ex) throws IOException {
        if (CorsUtil.handlePreflight(ex)) return;
        CorsUtil.addCorsHeaders(ex);

        try {
            handleRequest(ex);
        } catch (ValidationException e) {
            sendError(ex, 400, e.getMessage());
        } catch (AuthenticationException e) {
            sendError(ex, 401, e.getMessage());
        } catch (AuthorizationException e) {
            sendError(ex, 403, e.getMessage());
        } catch (Exception e) {
            sendError(ex, 500, e.getMessage());
        }
    }

    protected abstract void handleRequest(HttpExchange ex) throws Exception;

    protected String readBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    protected void sendResponse(HttpExchange ex, int code, Object obj) throws IOException {
        String json = JsonUtil.toJson(obj);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(code, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    protected void sendError(HttpExchange ex, int code, String message) throws IOException {
        String json = "{\"success\":false,\"error\":\"" + JsonUtil.escape(message) + "\"}";
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(code, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    protected Integer getUserId(HttpExchange ex) {
        String auth = ex.getRequestHeaders().getFirst("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) return null;
        String token = auth.substring(7);
        return tokenManager.getUserId(token);
    }

    protected String getRequiredUserId(HttpExchange ex) throws AuthenticationException {
        Integer userId = getUserId(ex);
        if (userId == null) throw new AuthenticationException("Invalid or missing token");
        return userId.toString();
    }

    protected <T> T parseBody(HttpExchange ex, Class<T> clazz) throws IOException {
        String body = readBody(ex);
        return JsonUtil.fromJson(body, clazz);
    }
}