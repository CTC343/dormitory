package com.example.springboot.service;

import com.example.springboot.service.dto.*;

public interface AssistantLlmClient {
    AssistantLlmResponse complete(AssistantLlmRequest a);
}
