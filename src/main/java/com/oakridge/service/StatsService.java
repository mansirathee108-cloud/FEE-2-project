package com.oakridge.service;

import com.oakridge.dao.StatsDao;
import com.oakridge.model.Stats;

public class StatsService {
    private final StatsDao statsDao = new StatsDao();

    public Stats getDashboardStats() {
        return statsDao.getDashboardStats();
    }

    public Stats getSafetyIndex() {
        return statsDao.getSafetyIndex();
    }
}