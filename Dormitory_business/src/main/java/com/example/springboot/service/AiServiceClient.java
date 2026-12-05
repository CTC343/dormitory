package com.example.springboot.service;

import com.example.springboot.service.dto.*;

public interface AiServiceClient {
    AiServiceAnalyzeResponse analyze(AiServiceAnalyzeRequest a);

    void feedback(AiRepairFeedbackRequest b);

    AiRepairMetricsResponse metrics();
}
