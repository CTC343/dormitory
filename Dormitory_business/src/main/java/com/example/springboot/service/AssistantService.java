package com.example.springboot.service;

import com.example.springboot.service.dto.*;
import javax.servlet.http.HttpSession;

public interface AssistantService {
    AssistantResponse execute(AssistantRequest a, HttpSession b);
}
