package com.example.springboot.service.dto;

import lombok.*;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssistantLlmRequest {
    private String message;
    private String role;
    private String currentPath;
    private List<Map<String, Object>> allowedCapabilities = new ArrayList<>();
}
