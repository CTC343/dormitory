package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.UtilityConfig;
import javax.servlet.http.HttpSession;
import java.util.*;

public interface UtilityService {
    Page<Map<String, Object>> findLatest(Integer a, Integer b, String c, HttpSession d);

    List<?> history(Integer e, HttpSession f);

    Map<String, Object> monthlyUsage(Integer g, HttpSession h);

    UtilityConfig getConfig();

    int updateConfig(UtilityConfig i, HttpSession j);

    int simulate(String k, HttpSession l);

    void simulateAllRooms(String m);

    Page<Map<String, Object>> findAlerts(Integer n, Integer o, HttpSession p);

    Map<String, Object> homeAlerts(HttpSession q);

    int handleAlert(Integer id, HttpSession r);
}
