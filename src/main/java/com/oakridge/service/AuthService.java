package com.oakridge.service;

import com.oakridge.dao.UserDao;
import com.oakridge.exception.AuthenticationException;
import com.oakridge.exception.ValidationException;
import com.oakridge.model.User;
import com.oakridge.util.TokenManager;

public class AuthService {
    private final UserDao userDao = new UserDao();
    private final TokenManager tokenManager = TokenManager.getInstance();

    public AuthResult login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Username is required");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Password is required");
        }
        if (username.length() > 50) {
            throw new ValidationException("Username too long");
        }
        if (password.length() > 100) {
            throw new ValidationException("Password too long");
        }

        User user = userDao.authenticate(username.trim(), password);
        if (user == null) {
            throw new AuthenticationException("Invalid credentials");
        }

        String token = tokenManager.createToken(user.getId());
        return new AuthResult(token, user);
    }

    public void logout(String token) {
        if (token != null) {
            tokenManager.removeToken(token);
        }
    }

    public Integer validateToken(String token) {
        if (token == null || !tokenManager.validateToken(token)) {
            return null;
        }
        return tokenManager.getUserId(token);
    }

    public static class AuthResult {
        public final String token;
        public final User user;

        public AuthResult(String token, User user) {
            this.token = token;
            this.user = user;
        }
    }
}