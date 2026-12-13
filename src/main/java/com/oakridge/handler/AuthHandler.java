package com.oakridge.handler;

import com.oakridge.service.AuthService;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class AuthHandler extends BaseHandler {
    private final AuthService authService = new AuthService();

    @Override
    protected void handleRequest(HttpExchange ex) throws Exception {
        if ("POST".equals(ex.getRequestMethod()) && ex.getRequestURI().getPath().endsWith("/login")) {
            handleLogin(ex);
        } else if ("POST".equals(ex.getRequestMethod()) && ex.getRequestURI().getPath().endsWith("/logout")) {
            handleLogout(ex);
        } else {
            sendError(ex, 405, "Method not allowed");
        }
    }

    private void handleLogin(HttpExchange ex) throws IOException {
        LoginRequest req = parseBody(ex, LoginRequest.class);
        AuthService.AuthResult result = authService.login(req.username, req.password);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("token", result.token);
        Map<String, Object> user = new HashMap<>();
        user.put("id", result.user.getId());
        user.put("username", result.user.getUsername());
        user.put("role", result.user.getRole());
        response.put("user", user);
        sendResponse(ex, 200, response);
    }

    private void handleLogout(HttpExchange ex) throws IOException {
        Integer userId = getUserId(ex);
        if (userId != null) {
            authService.logout(ex.getRequestHeaders().getFirst("Authorization").substring(7));
        }
        sendResponse(ex, 200, Map.of("success", true));
    }

    public static class LoginRequest {
        public String username;
        public String password;
    }
}