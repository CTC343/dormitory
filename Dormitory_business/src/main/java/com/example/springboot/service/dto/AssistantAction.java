package com.example.springboot.service.dto;

import lombok.*;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssistantAction {
    private String type;
    private String label;
    private String module;
    private String route;
    private Map<String, Object> payload = new LinkedHashMap<>();
}
