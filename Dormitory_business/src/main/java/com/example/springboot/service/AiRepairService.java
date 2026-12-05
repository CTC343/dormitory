package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.AiRepairRequest;
import com.example.springboot.service.dto.*;
import javax.servlet.http.HttpSession;
import java.util.*;

public interface AiRepairService {
    Map<String, Object> analyze(AiRepairAnalyzeRequest a, HttpSession b);

    List<AiRepairRequest> mine(HttpSession c);

    Page<AiRepairRequest> pending(Integer d, Integer e, String f, HttpSession g);

    Map<String, Object> confirm(String h, AiRepairConfirmRequest i, HttpSession j);

    void reject(String k, String l, HttpSession m);

    void feedback(AiRepairFeedbackRequest n, HttpSession o);

    AiRepairMetricsResponse metrics(HttpSession p);
}
