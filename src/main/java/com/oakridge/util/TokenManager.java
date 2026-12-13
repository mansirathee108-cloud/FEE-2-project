package com.oakridge.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

public class TokenManager {
    private final Map<String, Integer> tokenToUserId = new ConcurrentHashMap<>();
    private final Map<Integer, String> userIdToToken = new ConcurrentHashMap<>();

    public String createToken(int userId) {
        String token = UUID.randomUUID().toString();
        tokenToUserId.put(token, userId);
        userIdToToken.put(userId, token);
        return token;
    }

    public boolean validateToken(String token) {
        return token != null && tokenToUserId.containsKey(token);
    }

    public Integer getUserId(String token) {
        return tokenToUserId.get(token);
    }

    public void removeToken(String token) {
        Integer userId = tokenToUserId.remove(token);
        if (userId != null) {
            userIdToToken.remove(userId);
        }
    }

    public void removeTokenForUser(int userId) {
        String token = userIdToToken.remove(userId);
        if (token != null) {
            tokenToUserId.remove(token);
        }
    }

    public void cleanupExpired() {
    }
}