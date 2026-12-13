package com.oakridge.service;

import com.oakridge.dao.PanicDao;
import com.oakridge.exception.AuthorizationException;
import com.oakridge.model.PanicState;

public class PanicService {
    private final PanicDao panicDao = new PanicDao();

    public PanicState getPanicState() {
        return panicDao.getPanicState();
    }

    public PanicState setPanicState(boolean active, String role, int userId) {
        if (!"MAYOR".equals(role) && !"POLICE".equals(role)) {
            throw new AuthorizationException("Only MAYOR or POLICE can toggle panic mode");
        }
        panicDao.setPanicState(active, userId);
        return panicDao.getPanicState();
    }
}