package com.oakridge.handler;

import com.oakridge.model.PanicState;
import com.oakridge.service.PanicService;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.*;

public class PanicHandler extends BaseHandler {
    private final PanicService panicService = new PanicService();

    @Override
    protected void handleRequest(HttpExchange ex) throws Exception {
        String method = ex.getRequestMethod();
        if ("POST".equals(method)) {
            handleSetPanic(ex);
        } else if ("GET".equals(method)) {
            handleGetPanic(ex);
        } else {
            sendError(ex, 405, "Method not allowed");
        }
    }

    private void handleSetPanic(HttpExchange ex) throws IOException {
        Integer userId = getUserId(ex);
        if (userId == null) { sendError(ex, 401, "Unauthorized"); return; }

        String role = getUserRole(userId);
        SetPanicRequest req = parseBody(ex, SetPanicRequest.class);
        PanicState state = panicService.setPanicState(req.panicActive, role, userId);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("panicMode", Map.of("panicActive", state.isPanicActive(), "updatedAt", state.getUpdatedAt()));
        sendResponse(ex, 200, response);
    }

    private void handleGetPanic(HttpExchange ex) throws IOException {
        PanicState state = panicService.getPanicState();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("panicMode", Map.of("panicActive", state.isPanicActive(), "updatedAt", state.getUpdatedAt()));
        sendResponse(ex, 200, response);
    }

    private String getUserRole(Integer userId) {
        com.oakridge.dao.UserDao userDao = new com.oakridge.dao.UserDao();
        com.oakridge.model.User user = userDao.findById(userId);
        return user != null ? user.getRole() : "CITIZEN";
    }

    public static class SetPanicRequest {
        public boolean panicActive;
    }
}