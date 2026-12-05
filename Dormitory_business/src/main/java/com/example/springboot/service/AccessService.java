package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.*;
import javax.servlet.http.HttpSession;
import java.util.Map;

public interface AccessService {
    Page<StudentReturnRecord> findReturnRecords(Integer a, Integer b, String c, HttpSession d);

    int addReturnRecord(StudentReturnRecord e, HttpSession f);

    int updateReturnRecord(Integer id, StudentReturnRecord g, HttpSession h);

    int deleteReturnRecord(Integer id, HttpSession i);

    Page<Map<String, Object>> findLateAlerts(Integer j, Integer k, HttpSession l);

    Map<String, Object> homeAlerts(HttpSession m);

    int handleLateAlert(Integer id, HttpSession n);

    Page<LargeItemRecord> findLargeItemRecords(Integer o, Integer p, String q, HttpSession r);

    int addLargeItemRecord(LargeItemRecord s, HttpSession t);

    int updateLargeItemRecord(Integer id, LargeItemRecord u, HttpSession v);

    int deleteLargeItemRecord(Integer id, HttpSession w);
}
